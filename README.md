# FTB Economy

FTB Economy is both a currency system and a shopfront system, allowing server admins and modpack makers to create shopfronts for players to use, and also allowing players to create their own shops to trade goods with other players.

## Currency

FTB Economy's currency is "ftbcoin", unit `FTB¢`. Every player has a personal ftbcoin account, and there are commands to manage it:

* `/ftbeconomy balance get <name-or-uuid>` - show player's balance
* `/ftbeconomy balance add <name-or-uuid> amount` - adjust player's balance upward
* `/ftbeconomy balance remove <name-or-uuid> amount` - adjust player's balance downward
* `/ftbeconomy balance set <name-or-uuid> amount` - set player's balance to an absolute amount

## Trade Resources

FTB Economy has a highly extensible trade resource system, with the following built-in resources:

* Items
* Fluids
* Experience
* FTB coin

Other trade resources could be added by any mod - it's just a matter of registering one via the normal NeoForge registration system. E.g. a magic mod could register a trade resource of some magical mana quantity it provides, along with a way of transferring it to/from a player, or extracting it from a block.

There's also an API for this (and everything else in the mod), and I plan to integrate the currency API with FTB XMod Compat.

## Trade Offers

A trade offer consists of a list of trade resources the player wants, and a list of trade resources they will give in return. A list of trade resource is called a "resource bundle", and these are always traded as a single unit, i.e. all or nothing.

For example a trade offer might be "1 diamond and 1 emerald for 10 FTBcoin". The diamond & emeralds must both be available, or the offer cannot be fulfilled - no partial trades.

## Player Shops

Every player has a shop, which is created for them when they log in, if it doesn't exist already. A shop has zero or more **trade offers**, which are resources offered by the player in return for some resources they want.

Players can place down a "Shop" block, which is automatically connected to their player shop - when they or any other player right clicks the Shop, a GUI for their player shop is opened. The owner of the player shop gets an Edit button the GUI top-right, which allows them to add new trade offers, or edit/remove existing offers.

## Server Shops

Server shops must be created by command (by a player with game master or better permission):

* `/ftbeconomy server-shop create <short-name> <display-name>`

`short-name` is any alphanumeric string (including '_' and '-' characters) and is used to refer to the server shop in subsequent commands. `display-name` is raw JSON text, and is used as the displayed name in GUI's for the server shop.

A server shop can be opened from a Shop block: place down the block, and open its GUI while in creative mode. By default, it's connected to your player shop, but you can connect it to any server shop with the "settings" button in the top left.

Server shops can also be opened with a command (admin privileges required, of course):

* `/ftbeconomy server-shop open <short-name>`

To delete a server shop:

* `/ftbeconomy server-shop delete <short-name>`

And to change the display name:

* `/ftbeconomy server-shop display-name <short-name> <new-display-name>`

### Restock Rules

Restock rules are a mechanism by which stock levels in a server shop can be automatically maintained at a desired level. Rules specify:

* the desired level of a particular resource
* the amount by which current levels should be adjusted toward the desired level
* the frequency of that adjustment
* whether the current level can also be adjusted _downward_ towards the desired level

To add/edit/remove restock rules, use the "Restock Rules" button in the Stock Manager GUI for a server shop (need to be an admin player in creative mode to use a Stock Manager connected to a server shop).
