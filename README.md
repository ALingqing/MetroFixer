# MetroFixer

Metro addon for the QingYu server. On Leaf 26.2, it checks AuthMe Reloaded's public API and cancels vehicle-entry events when an unauthenticated player attempts to board a Metro-tagged minecart. Ordinary minecarts and authenticated players are unaffected.

This addon was created to address [QY-SERVER-IUSSE issue #65](https://github.com/MCQingYu-Team/QY-SERVER-IUSSE/issues/65).

## Requirements

- Leaf/Paper 26.2 with Java 25
- Metro
- AuthMe Reloaded with its v3 API

## Build

Run `mvn clean verify` with JDK 25. The plugin jar is `target/metrofixer-1.0.0.jar`.

Install the jar in `plugins/` alongside Metro and AuthMe, then restart the server.

## License

Licensed under the GNU General Public License v3.0. See `LICENSE`.