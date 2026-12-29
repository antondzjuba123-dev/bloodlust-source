using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.Globalization;
using System.IO;
using System.Linq;
using System.Reflection;
using System.Text.RegularExpressions;
using System.Threading.Tasks;
using System.Web.Script.Serialization;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Input;
using System.Windows.Markup;
using System.Windows.Media;
using System.Windows.Media.Animation;
using System.Windows.Media.Imaging;
using System.Windows.Shapes;
using Path = System.IO.Path;

// Written for the C# 5 compiler that comes with Windows, so that nothing has to be installed to build it.
namespace Bloodlust.Installer {
	public static class Program {
		[STAThread]
		public static void Main() {
			// The same place the Minecraft Launcher and Fabric's own installer use.
			string minecraft = Path.Combine(Environment.GetEnvironmentVariable("APPDATA") ?? "", ".minecraft");
			new Application().Run(new InstallerWindow(minecraft).Window);
		}
	}

	public enum FabricState { Missing, OtherVersion, TooOld, Ready }

	/** Everything that touches the disk. Knows nothing about the window. */
	public static class Setup {
		public const string ProfileName = "Bloodlust " + BuildInfo.Minecraft;
		private const string ProfileId = "bloodlust-" + BuildInfo.Minecraft;
		private const string FabricName = "fabric-loader-" + BuildInfo.Loader + "-" + BuildInfo.Minecraft;
		/** Where the launcher keeps its profiles. The one from the Microsoft Store has a file of its own. */
		private static readonly string[] ProfileFiles = { "launcher_profiles.json", "launcher_profiles_microsoft_store.json" };
		private static readonly Regex OurJar = new Regex(@"^bloodlust-\d+(\.\d+)+-\d+(\.\d+)+\.jar$", RegexOptions.IgnoreCase);

		public static bool HasMinecraft(string folder) {
			return ProfileFiles.Any(name => File.Exists(Path.Combine(folder, name))) || Directory.Exists(Path.Combine(folder, "versions"));
		}

		/** Fabric adds a folder such as "fabric-loader-0.18.4-1.21.11" to the versions. */
		public static FabricState FindFabric(string folder) {
			string versions = Path.Combine(folder, "versions");

			if (!Directory.Exists(versions)) {
				return FabricState.Missing;
			}

			FabricState best = FabricState.Missing;

			foreach (string path in Directory.GetDirectories(versions, "fabric-loader-*")) {
				string name = Path.GetFileName(path);
				Match match = Regex.Match(name, @"^fabric-loader-(\d+(?:\.\d+)+)[^-]*-(.+)$");

				if (!match.Success || !File.Exists(Path.Combine(path, name + ".json"))) {
					continue;
				}

				FabricState state = match.Groups[2].Value != BuildInfo.Minecraft ? FabricState.OtherVersion
					: new Version(match.Groups[1].Value) < new Version(BuildInfo.MinLoader) ? FabricState.TooOld
					: FabricState.Ready;

				if (state > best) {
					best = state;
				}
			}

			return best;
		}

		/**
		 * Does what Fabric's own installer does: adds Fabric to the versions, and a profile that starts it to the launcher.
		 * The launcher downloads everything else on the first start. Other versions and profiles are left alone.
		 */
		public static void InstallFabric(string folder) {
			// All of them are read before anything is written, so that a damaged one changes nothing.
			Dictionary<string, string> changed = ProfileFiles.Select(name => Path.Combine(folder, name)).Where(File.Exists)
				.ToDictionary(path => path, path => AddProfile(File.ReadAllText(path)));

			if (changed.Count == 0) {
				throw new FileNotFoundException("The Minecraft Launcher has no list of profiles in " + folder);
			}

			string version = Path.Combine(folder, "versions", FabricName);
			Directory.CreateDirectory(version);

			using (Stream fabric = Open("fabric.json"))
			using (FileStream file = File.Create(Path.Combine(version, FabricName + ".json"))) {
				fabric.CopyTo(file);
			}

			foreach (KeyValuePair<string, string> list in changed) {
				string temporary = list.Key + ".tmp";
				File.WriteAllText(temporary, list.Value); // UTF-8 without a mark at the start, like the launcher writes it
				File.Replace(temporary, list.Key, list.Key + ".before-bloodlust");
			}
		}

		/** Whether the launcher has the profile that InstallFabric adds. People who had Fabric before use their own. */
		public static bool HasProfile(string folder) {
			return ProfileFiles.Select(name => Path.Combine(folder, name)).Any(path => File.Exists(path) && File.ReadAllText(path).Contains("\"" + ProfileId + "\""));
		}

		private static string AddProfile(string text) {
			var json = new JavaScriptSerializer { MaxJsonLength = int.MaxValue };
			Dictionary<string, object> all;

			try {
				all = json.DeserializeObject(text) as Dictionary<string, object>;
			} catch (ArgumentException) {
				all = null;
			}

			if (all == null) {
				throw new IOException("The Minecraft Launcher's list of profiles can't be read.");
			}

			object found;
			var profiles = all.TryGetValue("profiles", out found) ? found as Dictionary<string, object> : null;

			if (profiles == null) {
				all["profiles"] = profiles = new Dictionary<string, object>();
			}

			string now = DateTime.UtcNow.ToString("yyyy-MM-dd'T'HH:mm:ss.fff'Z'", CultureInfo.InvariantCulture);
			var profile = profiles.TryGetValue(ProfileId, out found) ? found as Dictionary<string, object> : null;

			if (profile == null) {
				using (Stream icon = Open("icon.png"))
				using (var bytes = new MemoryStream()) {
					icon.CopyTo(bytes);
					profiles[ProfileId] = profile = new Dictionary<string, object> {
						{ "name", ProfileName }, { "type", "custom" }, { "created", now },
						{ "icon", "data:image/png;base64," + Convert.ToBase64String(bytes.ToArray()) }
					};
				}
			}

			profile["lastVersionId"] = FabricName;
			profile["lastUsed"] = now; // the launcher selects the newest one
			return json.Serialize(all);
		}

		/** Puts the mod in the mods folder and takes older versions of it out. Other mods are left alone. */
		public static void Install(string folder) {
			string mods = Path.Combine(folder, "mods");
			string target = Path.Combine(mods, BuildInfo.JarName);
			string temporary = target + ".tmp";
			Directory.CreateDirectory(mods);

			try {
				using (Stream jar = Open("mod.jar"))
				using (FileStream file = File.Create(temporary)) {
					jar.CopyTo(file);
				}

				foreach (string old in Directory.GetFiles(mods, "bloodlust-*.jar").Where(f => OurJar.IsMatch(Path.GetFileName(f)))) {
					File.Delete(old);
				}

				File.Move(temporary, target);
			} finally {
				if (File.Exists(temporary)) {
					File.Delete(temporary);
				}
			}
		}

		public static Stream Open(string resource) {
			return Assembly.GetExecutingAssembly().GetManifestResourceStream(resource);
		}
	}

	/** The window: looks for Minecraft, adds Fabric if it isn't there, installs the mod, and explains what to do next. */
	public sealed class InstallerWindow {
		private const string FabricPage = "https://fabricmc.net/use/installer/";
		private static readonly Brush Text = Paint("#F3F3F6");
		private static readonly Brush Muted = Paint("#9C9CA8");
		private static readonly Brush Accent = Paint("#D1394A");
		private static readonly Brush Good = Paint("#7BE495");
		private static readonly Brush Warning = Paint("#FFB454");

		/** Can be replaced, so that tests don't open a browser. */
		public static Action<string> OpenLink = link => Process.Start(link);
		/** An open launcher writes its own list of profiles when it closes, and ours would be gone. */
		public static Func<bool> LauncherIsOpen = () => Process.GetProcessesByName("MinecraftLauncher").Length > 0;

		public readonly Window Window;
		private readonly string minecraft;
		private readonly List<Step> steps = new List<Step>();

		public InstallerWindow(string minecraft) {
			this.minecraft = minecraft;

			using (Stream xaml = Setup.Open("window.xaml")) {
				Window = (Window) XamlReader.Load(xaml);
			}

			var logo = new BitmapImage();
			logo.BeginInit();
			logo.CacheOption = BitmapCacheOption.OnLoad;
			logo.StreamSource = Setup.Open("logo.png");
			logo.EndInit();
			Find<Image>("Logo").Source = logo;
			Window.Icon = logo;
			Find<TextBlock>("Version").Text = "Version " + BuildInfo.Version + " for Minecraft " + BuildInfo.Minecraft;
			Find<Button>("Close").Click += delegate { Window.Close(); };
			Find<Grid>("Header").MouseLeftButtonDown += delegate(object sender, MouseButtonEventArgs e) {
				if (e.ButtonState == MouseButtonState.Pressed) {
					Window.DragMove();
				}
			};
			Window.KeyDown += delegate(object sender, KeyEventArgs e) {
				if (e.Key == Key.Escape) {
					Window.Close();
				}
			};
			Window.Loaded += async delegate { await Run(false); };
		}

		private async Task Run(bool launcherMayBeOpen) {
			steps.Clear();
			Find<StackPanel>("Steps").Children.Clear();
			Find<StackPanel>("Buttons").Children.Clear();
			Find<Border>("Result").Visibility = Visibility.Collapsed;
			Find<Border>("Note").Visibility = Visibility.Collapsed;
			Step findMinecraft = AddStep("Looking for Minecraft");
			Step findFabric = AddStep("Looking for Fabric " + BuildInfo.Minecraft);
			Step install = AddStep("Installing Bloodlust");
			Step current = findMinecraft;

			try {
				current.Start();
				await Task.Delay(700);

				if (!await Task.Run(() => Setup.HasMinecraft(minecraft))) {
					current.Finish(false, "Not found");
					ShowNoMinecraft();
					return;
				}

				current.Finish(true, "Found");
				current = findFabric;
				current.Start();
				await Task.Delay(700);
				FabricState fabric = await Task.Run(() => Setup.FindFabric(minecraft));

				if (fabric != FabricState.Ready) {
					if (!launcherMayBeOpen && await Task.Run(LauncherIsOpen)) {
						current.Finish(false, "Waiting");
						ShowLauncherIsOpen();
						return;
					}

					current.Say("Adding it");
					await Task.Delay(500);
					string problem = await Task.Run(() => TryInstallFabric());

					if (problem != null) {
						current.Finish(false, "Failed");
						ShowNoFabric(problem);
						return;
					}
				}

				current.Finish(true, fabric == FabricState.Ready ? "Found" : "Added");
				current = install;
				current.Start();
				await Task.Delay(700);
				await Task.Run(() => Setup.Install(minecraft));
				current.Finish(true, "Done");
				ShowInstalled(await Task.Run(() => Setup.HasProfile(minecraft)), fabric != FabricState.Ready);
			} catch (Exception problem) {
				if (!(problem is IOException) && !(problem is UnauthorizedAccessException)) {
					throw;
				}

				current.Finish(false, "Failed");
				ShowProblem(problem.Message);
			}
		}

		/** Null if it worked, otherwise what went wrong. */
		private string TryInstallFabric() {
			try {
				Setup.InstallFabric(minecraft);
				return null;
			} catch (IOException problem) {
				return problem.Message;
			} catch (UnauthorizedAccessException problem) {
				return problem.Message;
			}
		}

		private void ShowInstalled(bool ourProfile, bool firstStart) {
			Show("Bloodlust is installed", Good, "How to use it:");
			AddLine(1, "Open the Minecraft Launcher.");
			AddLine(2, "Next to the Play button, choose " + (ourProfile ? Setup.ProfileName : "Fabric (fabric-loader-" + BuildInfo.Minecraft + ")") + ".");
			AddLine(3, firstStart ? "Click Play. The first start takes a little longer." : "Click Play to launch the game.");
			AddLine(4, "Open a world and press Right Shift for the menu.");
			AddButton("Open mods folder", false, () => Process.Start("explorer.exe", "\"" + Path.Combine(minecraft, "mods") + "\""));
			AddButton("Done", true, Window.Close);
		}

		private void ShowLauncherIsOpen() {
			Show("Close the Minecraft Launcher", Warning, "Bloodlust adds Fabric to the launcher's profiles, and that only works while the launcher is closed. "
				+ "Close it, then click Try again.");
			AddButton("Continue anyway", false, async () => await Run(true));
			AddButton("Try again", true, async () => await Run(false));
		}

		/** Only when it couldn't be added. Fabric's own installer is the other way to get it. */
		private void ShowNoFabric(string problem) {
			Show("Fabric couldn't be added", Warning, "Bloodlust needs Fabric for Minecraft " + BuildInfo.Minecraft
				+ ". You can install it yourself. It is free and takes about a minute.\n\n" + problem);
			AddButton("Try again", false, async () => await Run(false));
			AddButton("Go to the Fabric download page", true, GoToFabric);
		}

		private void GoToFabric() {
			try {
				OpenLink(FabricPage);
			} catch (System.ComponentModel.Win32Exception) {
				// No browser is set up. The address is on screen, so it can still be typed.
			}

			Show("Install Fabric", Warning, "The download page is " + FabricPage);
			AddLine(1, "Download the Fabric installer for Windows and open it.");
			AddLine(2, "Choose Minecraft version " + BuildInfo.Minecraft + " and click Install.");
			Find<TextBlock>("NoteText").Text = "Got Fabric installed? Close this installer and open it again.";
			Find<Border>("Note").Visibility = Visibility.Visible;
			AddButton("Open the page again", false, GoToFabric);
			AddButton("Close installer", true, Window.Close);
		}

		private void ShowNoMinecraft() {
			Show("Error: Minecraft isn't installed", Accent, "Bloodlust couldn't find Minecraft: Java Edition on this computer. "
				+ "Install it, start it once from the Minecraft Launcher, then open this installer again.\n\nLooked in " + minecraft);
			AddButton("Close", true, Window.Close);
		}

		private void ShowProblem(string details) {
			Show("Bloodlust couldn't be installed", Accent, "If Minecraft is running, close it and try again.\n\n" + details);
			AddButton("Close", false, Window.Close);
			AddButton("Try again", true, async () => await Run(false));
		}

		private void Show(string title, Brush color, string text) {
			Find<TextBlock>("ResultTitle").Text = title;
			Find<TextBlock>("ResultTitle").Foreground = color;
			Find<TextBlock>("ResultText").Text = text;
			Find<StackPanel>("ResultList").Children.Clear();
			Find<StackPanel>("Buttons").Children.Clear();
			var result = Find<Border>("Result");
			result.Visibility = Visibility.Visible;
			result.BeginAnimation(UIElement.OpacityProperty, new DoubleAnimation(0, 1, TimeSpan.FromMilliseconds(220)));
		}

		private void AddLine(int number, string text) {
			var line = new DockPanel { Margin = new Thickness(0, 6, 0, 0) };
			line.Children.Add(new TextBlock { Text = number + ".", Width = 20, FontSize = 13, Foreground = Muted });
			line.Children.Add(new TextBlock { Text = text, FontSize = 13, TextWrapping = TextWrapping.Wrap, Foreground = Text });
			Find<StackPanel>("ResultList").Children.Add(line);
		}

		private void AddButton(string label, bool main, Action action) {
			var button = new Button { Content = label, Style = (Style) Window.FindResource(main ? "Main" : "Quiet"), IsDefault = main };
			button.Click += delegate { action(); };
			Find<StackPanel>("Buttons").Children.Add(button);
		}

		private Step AddStep(string text) {
			var step = new Step(text);
			steps.Add(step);
			Find<StackPanel>("Steps").Children.Add(step.Row);
			return step;
		}

		private T Find<T>(string name) where T : class {
			return (T) Window.FindName(name);
		}

		private static Brush Paint(string color) {
			var brush = (Brush) new BrushConverter().ConvertFromString(color);
			brush.Freeze();
			return brush;
		}

		/** One line with a mark that turns while it is busy, and ends as a tick or a cross. */
		private sealed class Step {
			public readonly DockPanel Row = new DockPanel { Margin = new Thickness(0, 5, 0, 5) };
			private readonly Grid mark = new Grid { Width = 18, Height = 18, Margin = new Thickness(0, 0, 12, 0) };
			private readonly TextBlock detail = new TextBlock { FontSize = 12, Foreground = Muted, VerticalAlignment = VerticalAlignment.Center };
			private readonly TextBlock label;

			public Step(string text) {
				label = new TextBlock { Text = text, FontSize = 13.5, Foreground = Muted, VerticalAlignment = VerticalAlignment.Center };
				mark.Children.Add(new Ellipse { Stroke = Paint("#3C3C45"), StrokeThickness = 1.5 });
				DockPanel.SetDock(detail, Dock.Right);
				Row.Children.Add(mark);
				Row.Children.Add(detail);
				Row.Children.Add(label);
			}

			public void Start() {
				label.Foreground = Text;
				var turn = new RotateTransform(0, 9, 9);
				mark.Children.Add(new System.Windows.Shapes.Path {
					Data = Geometry.Parse("M9,0.75 A8.25,8.25 0 0 1 17.25,9"), Stroke = Accent, StrokeThickness = 1.5, RenderTransform = turn
				});
				turn.BeginAnimation(RotateTransform.AngleProperty,
					new DoubleAnimation(0, 360, TimeSpan.FromSeconds(0.8)) { RepeatBehavior = RepeatBehavior.Forever });
			}

			public void Say(string text) {
				detail.Text = text;
			}

			public void Finish(bool good, string result) {
				Brush color = good ? Good : Accent;
				mark.Children.Clear();
				mark.Children.Add(new Ellipse { Stroke = color, StrokeThickness = 1.5 });
				mark.Children.Add(new System.Windows.Shapes.Path {
					Data = Geometry.Parse(good ? "M5,9.3 L7.9,12.2 L13,6.6" : "M6,6 L12,12 M12,6 L6,12"), Stroke = color, StrokeThickness = 1.6
				});
				detail.Text = result;
			}
		}
	}
}
