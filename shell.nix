{ pkgs ? import <nixpkgs> {} }:

let
  libs = with pkgs; [
    libX11 libXrender libXtst libXi
    libXrandr libXcursor libXinerama gtk3 glib
    libGL fontconfig freetype
    libxxf86vm
  ];
in
pkgs.mkShell {
  packages = libs ++ [ pkgs.maven pkgs.jdk21 ];
  shellHook = ''
    export LD_LIBRARY_PATH="${pkgs.lib.makeLibraryPath libs}:$LD_LIBRARY_PATH"
  '';
}

