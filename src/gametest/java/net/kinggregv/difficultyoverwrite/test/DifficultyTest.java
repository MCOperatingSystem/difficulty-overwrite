package net.kinggregv.difficultyoverwrite.test;

import java.util.Properties;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.SelectedGameMode;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;

/** Clicks through the real screens, plays real hardcore worlds and joins a real server. Prints "[difficulty smoke test] OK". */
public final class DifficultyTest implements FabricClientGameTest {
	private ClientGameTestContext ctx;

	@Override
	public void runTest(ClientGameTestContext ctx) {
		this.ctx = ctx;
		createScreen();
		singleplayer();
		dedicatedServer();
		System.out.println("[difficulty smoke test] OK");
		System.out.flush();
	}

	private void createScreen() {
		ctx.runOnClient(mc -> CreateWorldScreen.openFresh(mc, () -> { }));
		ctx.waitForScreen(CreateWorldScreen.class);
		ctx.waitTicks(5);
		check(picked() == Difficulty.NORMAL, "survival doesn't start on Normal: " + picked());
		click("Game Mode");
		check(ctx.computeOnClient(mc -> ((CreateWorldScreen) screen(mc)).getUiState().isHardcore()), "test setup: not hardcore");
		check(picked() == Difficulty.HARD, "hardcore doesn't start on Hard: " + picked());
		click("Difficulty");
		check(picked() == Difficulty.PEACEFUL, "clicking difficulty in hardcore gave " + picked());
		ctx.takeScreenshot("create-peaceful");
		click("Difficulty");
		check(picked() == Difficulty.EASY, "clicking difficulty again gave " + picked());
		ctx.takeScreenshot("create-easy");
		click("Game Mode");
		check(picked() == Difficulty.NORMAL, "picking a hardcore difficulty changed the other modes to " + picked());
	}

	private void singleplayer() {
		TestWorldSave save;
		try (TestSingleplayerContext world = ctx.worldBuilder().adjustSettings(ui -> {
			ui.setGameMode(SelectedGameMode.HARDCORE);
			ui.setDifficulty(Difficulty.EASY);
		}).create()) {
			save = world.getWorldSave();
			ctx.waitTicks(20);
			world.getServer().runOnServer(server -> expect(server, Difficulty.EASY));

			openOptions();
			ctx.takeScreenshot("options");
			click("Difficulty");
			apply();
			ctx.waitTicks(5);
			world.getServer().runOnServer(server -> expect(server, Difficulty.NORMAL));
			check(ctx.computeOnClient(mc -> mc.level.getDifficulty()) == Difficulty.NORMAL, "the client wasn't told");
			ctx.runOnClient(mc -> setScreen(mc, null));

			world.getServer().runCommand("difficulty peaceful");
			world.getServer().runOnServer(server -> expect(server, Difficulty.PEACEFUL));
		}
		try (TestSingleplayerContext world = save.open()) {
			ctx.waitTicks(5);
			world.getServer().runOnServer(server -> expect(server, Difficulty.PEACEFUL));
			// dying still ends the world
			world.getServer().runCommand("kill @a");
			ctx.waitTicks(10);
			ctx.takeScreenshot("dead");
			check(ctx.computeOnClient(mc -> mc.level.getLevelData().isHardcore()), "the client's world isn't hardcore");
		}
		recreate(save);
	}

	private void recreate(TestWorldSave save) {
		ctx.runOnClient(mc -> {
			try (var access = mc.getLevelSource().createAccess(save.getSaveDirectory().getFileName().toString())) {
				var old = mc.createWorldOpenFlows().recreateWorldData(access);
				setScreen(mc, CreateWorldScreen.createFromExisting(mc, () -> { }, old.getFirst(), old.getSecond(), null));
			} catch (Exception e) {
				throw new AssertionError(e);
			}
		});
		ctx.waitTicks(3);
		check(picked() == Difficulty.PEACEFUL, "Re-Create gave " + picked());
	}

	private void dedicatedServer() {
		Properties properties = new Properties();
		properties.setProperty("hardcore", "true");
		properties.setProperty("difficulty", "normal");
		properties.setProperty("server-port", freePort());
		try (TestDedicatedServerContext server = ctx.worldBuilder()
				.adjustSettings(ui -> ui.setGameMode(SelectedGameMode.HARDCORE)).createServer(properties)) {
			server.runOnServer(s -> expect(s, Difficulty.NORMAL));
			try (var connection = server.connect()) {
				ctx.waitTicks(10);
				check(ctx.computeOnClient(mc -> mc.level.getDifficulty()) == Difficulty.NORMAL, "the client wasn't told by the server");
				server.runCommand("difficulty easy");
				server.runOnServer(s -> expect(s, Difficulty.EASY));
				ctx.waitTicks(5);
				check(ctx.computeOnClient(mc -> mc.level.getDifficulty()) == Difficulty.EASY, "the client wasn't told about /difficulty");
			}
		}
	}

	/** So that several versions can be checked at the same time. */
	private static String freePort() {
		try (var socket = new java.net.ServerSocket(0)) {
			return String.valueOf(socket.getLocalPort());
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	private static void expect(MinecraftServer server, Difficulty difficulty) {
		check(server.getWorldData().isHardcore(), "the world isn't hardcore");
		check(server.overworld().getDifficulty() == difficulty, "expected " + difficulty + ", got " + server.overworld().getDifficulty());
	}

	private Difficulty picked() {
		return ctx.computeOnClient(mc -> ((CreateWorldScreen) screen(mc)).getUiState().getDifficulty());
	}

	private void openOptions() {
		//? if >=26.3 {
		ctx.runOnClient(mc -> setScreen(mc, new net.minecraft.client.gui.screens.WorldOptionsScreen(null, mc.level)));
		//?} else if >=26.1 {
		/*ctx.runOnClient(mc -> setScreen(mc, new net.minecraft.client.gui.screens.options.WorldOptionsScreen(null, mc.level)));
		*///?} else {
		/*ctx.runOnClient(mc -> setScreen(mc, new net.minecraft.client.gui.screens.options.OptionsScreen(null, mc.options)));
		*///?}
		ctx.waitTicks(3);
	}

	private void apply() {
		//? if >=26.3
		click("Apply");
	}

	private static Screen screen(Minecraft mc) {
		//? if >=26.2 {
		return mc.gui.screen();
		//?} else {
		/*return mc.screen;
		*///?}
	}

	private static void setScreen(Minecraft mc, Screen screen) {
		//? if >=26.2 {
		mc.gui.setScreen(screen);
		//?} else {
		/*mc.setScreen(screen);
		*///?}
	}

	/** Clicks the button whose text starts with this, with the real mouse. */
	private void click(String text) {
		double[] at = ctx.computeOnClient(mc -> {
			for (GuiEventListener child : screen(mc).children()) {
				AbstractWidget found = find(child, text);
				if (found != null) {
					check(found.active, "\"" + found.getMessage().getString() + "\" can't be clicked");
					double scale = mc.getWindow().getGuiScale();
					return new double[] {(found.getX() + found.getWidth() / 2.0) * scale, (found.getY() + found.getHeight() / 2.0) * scale};
				}
			}
			throw new AssertionError("no button \"" + text + "\"");
		});
		ctx.getInput().setCursorPos(at[0], at[1]);
		ctx.waitTick();
		ctx.getInput().pressMouse(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT);
		ctx.waitTicks(2);
	}

	private static AbstractWidget find(GuiEventListener widget, String text) {
		if (widget instanceof net.minecraft.client.gui.components.events.ContainerEventHandler container) {
			for (GuiEventListener child : container.children()) {
				AbstractWidget found = find(child, text);
				if (found != null) return found;
			}
		}
		return widget instanceof AbstractWidget w && w.getMessage().getString().startsWith(text) ? w : null;
	}

	private static void check(boolean ok, String problem) {
		if (!ok) throw new AssertionError(problem);
	}
}
