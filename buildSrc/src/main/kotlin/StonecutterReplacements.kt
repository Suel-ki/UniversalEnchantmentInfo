import dev.kikugie.stonecutter.build.StonecutterBuildExtension

internal fun StonecutterBuildExtension.configureReplacements(ctx: Context) {
	fun isAtLeast(version: String) = eval(ctx.currentMcVersion, ">=$version")

	replacements.regex(isAtLeast("1.21.11")) {
		replace("\\bResourceLocation\\b", "Identifier", "\\bIdentifier\\b", "ResourceLocation")
		replace("\\blocation\\(\\)", "identifier()", "\\bidentifier\\(\\)", "location()")
	}
	replacements.regex(isAtLeast("26")) {
		replace("(?<!compat\\.)\\bGuiGraphics\\b", "GuiGraphicsExtractor", "(?<!compat\\.)\\bGuiGraphicsExtractor\\b", "GuiGraphics")
		replace("\\bdrawString\\(", "text(", "\\btext\\(", "drawString(")
		replace("\\bdrawCenteredString\\(", "centeredText(", "\\bcenteredText\\(", "drawCenteredString(")
		replace("\\brenderContent\\(", "extractContent(", "\\bextractContent\\(", "renderContent(")
		replace("\\.setScreen\\(", ".setScreenAndShow(", "\\.setScreenAndShow\\(", ".setScreen(")
	}
	replacements.string(isAtLeast("26.4.1")) {
		replace("net.minecraft.client.renderer.RenderPipelines", "net.minecraft.client.gui.GuiPipeline")
		replace("RenderPipelines.GUI_TEXTURED", "GuiPipeline.TEXTURED")
		replace("Mth.clamp", "Math.clamp")
		replace("runtime.getRecipesGui()", "runtime.getGuiRuntime().getRecipesGui()")
	}
}
