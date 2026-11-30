# Bundled fonts

The **Fira Mono Nerd Font** files used by the application live in this folder.

Bundled weights (copied from `C:\Users\sigma\Downloads\FiraMono`):

- `FiraMonoNerdFont-Regular.otf`
- `FiraMonoNerdFont-Medium.otf`
- `FiraMonoNerdFont-Bold.otf`

`AppFonts.install()` runs before the look and feel is applied, registers every
`.ttf` / `.otf` found here with Java, and uses the `FiraMono Nerd Font` family
for the whole interface. At startup the console prints the family and number of
weights loaded, so you can confirm the fonts were picked up.

Any other font file dropped into this folder is also registered. If you later
add `FiraMonoNerdFontMono-*.otf` or `FiraMonoNerdFontPropo-*.otf`, they are
available to Java but the application keeps using the standard family for the
interface.

Bold and Medium are real font files, so headings render properly. If they are
missing, Java derives a bold style from the Regular file instead.

If the folder is empty, the application falls back to a system font and still
starts normally.

**Attribution:** Fira Mono Nerd Font is a project of the Nerd Fonts community
(https://www.nerdfonts.com/) and is distributed under the SIL Open Font
License 1.1. Keep this note with the font files.

Do not rename the folder. Gradle copies everything here onto the application
classpath, which is how `AppFonts` finds the files after the app is packaged.
