# Crystal + Anchor Optimizer (Fabric 1.21.11, client-side)

- End crystals disappear the moment you hit them. If the server rejects the hit, the crystal returns after 2 seconds.
- Charged respawn anchors disappear the moment you use them (outside the Nether). The game restores them if the server disagrees.
- No auto-click, auto-place or auto-switch. No Fabric API needed.

Some servers ban optimizer mods. Check the rules before using it.

## Get the .jar (easiest: GitHub builds it for you)
1. Unzip this folder.
2. Make a free account at github.com and create a new repository.
3. Click "uploading an existing file" and drag in everything inside the folder, then commit.
4. Check that `.github/workflows/build.yml` is in the repository. If it is missing, use
   Add file > Create new file, type that path as the name and paste the file's contents.
5. Open the Actions tab, wait for the green check, open the run and download `mod-jar`.
6. Unzip it and put `crystal-anchor-optimizer-1.0.0.jar` (not the sources jar) in `.minecraft/mods`.

## Or build on your PC
Install JDK 25, open a terminal in this folder and run `gradlew.bat build` (Windows)
or `./gradlew build` (Mac/Linux). The jar is in `build/libs`.
