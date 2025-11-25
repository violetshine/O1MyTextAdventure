package net.violetshine.textadventure.app

import scala.io.StdIn.*
import net.violetshine.textadventure.*

val help =
	"List of commands that the game supports:\n" +
	"- help | this help command\n" +
	"- start | starts a new game\n" +
	"- player | prints the player's stats (HP and inventory)\n" +
	"- go [direction] | moves the player to the specified direction, which can be north, n, east, e, south, s, west, or w\n" +
	"- map | prints out the game map and details about the area the player is in\n" +
	"- get [itemname] | picks up the specified item (the item's name is the name found in the square brackets in the map command)\n" +
	"- drop [itemname] | drops the specified item from the player's inventory in the current area\n" +
	"- use [itemname] | uses the specified item in the player's inventory"

var game = Adventure()

def handleCommand(rawCommand: String) =
	// First clean up the raw command from the user - trim out the whitespace and
	// turn it into lowercase because having case-sensitive commands would be a little irritating.
	val command = rawCommand.toLowerCase.trim

	val verb = command.takeWhile( _ != ' ' )
	val modifiers = command.drop(verb.length).trim.split(' ')

	var executionResult: Option[String] = None

	// The commands "help" and "start" are special in that they don't require the game to be started.
	// The other commands do so they're in the else branch with a guard that ensures that the game has been started.
	if verb == "help" then
		executionResult = Some(help)
	else if verb == "start" then
		game = Adventure()
		executionResult = Some(game.start(modifiers.headOption))
	else
		if !game.started then
			executionResult = Some("The game hasn't been started yet!")
		else if game.isOver then
			executionResult = Some(game.gameOverMessage)
		else
			executionResult = verb match
				case "player" => Some(game.player.getOrElse("The game hasn't been started yet!").toString)
				case "go"     => Some(game.mapPlayer( _.go(modifiers.head) ))
				case "map"    => Some(game.asciiMap + game.mapPlayer( player => "\n\n" + player.location.toString ))
				case "get"    => Some(game.mapPlayer( _.get(modifiers.head) ))
				case "drop"   => Some(game.mapPlayer( _.drop(modifiers.head) ))
				case "use"    => Some(game.mapPlayer( _.use(modifiers.head, modifiers.tail) ))
				case other    => None

			if game.isOver then executionResult = executionResult.map( result => result + "\n\n" + game.gameOverMessage )
	end if

	val output = executionResult.getOrElse(s"$verb isn't a recognised command in this game!")
	println(s"\n$output\n") // Adding newlines around the output to make it more readable
end handleCommand

@main
def main(): Unit =
	println("Welcome to my O1 text adventure project! Enter the command \"start\" to start the game. Or enter \"exit\" at any time to quit the program.")
	println("You can also enter the command \"help\" to print out the list of commands.")
	println("")

	val enteredCommands = Iterator.continually(readLine("Command: "))
	enteredCommands.takeWhile( _ != "exit" ).foreach(handleCommand)
end main
