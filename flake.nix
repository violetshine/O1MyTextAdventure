{
  inputs = {
    nixpkgs.url = "github:nixos/nixpkgs/nixos-unstable";
    flake-parts.url = "github:hercules-ci/flake-parts";
  };

  outputs =
    inputs@{ flake-parts, ... }:
    flake-parts.lib.mkFlake { inherit inputs; } {
      systems = [
        "aarch64-darwin"
        "x86_64-linux"
      ];

      perSystem =
        { pkgs, ... }:
        {
          formatter = pkgs.writeShellScriptBin "nix-fmt" ''
            ${pkgs.alejandra}/bin/alejandra -q .
          '';

          devShells.default = pkgs.mkShellNoCC {
            packages = [
              pkgs.bloop
              pkgs.metals
              pkgs.sbt
              pkgs.scala
              pkgs.scalafmt
            ];
          };
        };
    };
}
