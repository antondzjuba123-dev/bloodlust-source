using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.IO;
using System.Linq;
using System.Reflection;
using System.Text.RegularExpressions;
using System.Threading.Tasks;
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
		private static readonly Regex OurJar = new Regex(@"^bloodlust-\d+(\.\d+)+-\d+(\.\d+)+\.jar$", RegexOptions.IgnoreCase);

		public static bool HasMinecraft(string folder) {
			return File.Exists(Path.Combine(folder, "launcher_profiles.json"))
				|| File.Exists(Path.Combine(folder, "launcher_profiles_microsoft_store.json"))
				|| Directory.Exists(Path.Combine(folder, "versions"));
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

	/** The window: looks for Minecraft, then Fabric, then installs, and explains what to do next. */
	public sealed class InstallerWindow {
		private const string FabricPage = "https://fabricmc.net/use/installer/";
		private static readonly Brush Text = Paint("#F3F3F6");
		private static readonly Brush Muted = Paint("#9C9CA8");
		private static readonly Brush Accent = Paint("#D1394A");
		private static readonly Brush Good = Paint("#7BE495");
		private static readonly Brush Warning = Paint("#FFB454");

		/** Can be replaced, so that tests don't open a browser. */
		public static Action<string> OpenLink = link => Process.Start(link);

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
			Window.Loaded += async delegate { await Run(); };
		}

		private async Task Run() {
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
					current.Finish(false, fabric == FabricState.TooOld ? "Too old" : "Not found");
					ShowNoFabric(fabric);
					return;
				}

				current.Finish(true, "Found");
				current = install;
				current.Start();
				await Task.Delay(700);
				await Task.Run(() => Setup.Install(minecraft));
				current.Finish(true, "Done");
				ShowInstalled();
			} catch (Exception problem) {
				if (!(problem is IOException) && !(problem is UnauthorizedAccessException)) {
					throw;
				}

				current.Finish(false, "Failed");
				ShowProblem(problem.Message);
			}
		}

		private void ShowInstalled() {
			Show("Bloodlust is installed", Good, "How to use it:");
			AddLine(1, "Open the Minecraft Launcher.");
			AddLine(2, "Next to the Play button, choose Fabric (fabric-loader-" + BuildInfo.Minecraft + ").");
			AddLine(3, "Click Play to launch the game.");
			AddLine(4, "Open a world and press Right Shift for the menu.");
			AddButton("Open mods folder", false, () => Process.Start("explorer.exe", "\"" + Path.Combine(minecraft, "mods") + "\""));
			AddButton("Done", true, Window.Close);
		}

		private void ShowNoFabric(FabricState state) {
			string need = "Bloodlust needs Fabric for Minecraft " + BuildInfo.Minecraft + ". ";
			string why = state == FabricState.TooOld ? "You have it, but it is older than " + BuildInfo.MinLoader + ". Install the newest one."
				: state == FabricState.OtherVersion ? "You have Fabric for another Minecraft version. Install it for this one too."
				: "It is free and takes about a minute to install.";
			Show(state == FabricState.TooOld ? "Fabric needs an update" : "Fabric isn't installed", Warning, need + why);
			AddButton("Close", false, Window.Close);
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
			AddButton("Try again", true, async () => await Run());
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
