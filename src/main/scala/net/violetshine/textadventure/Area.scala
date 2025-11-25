package net.violetshine.textadventure

import collection.mutable as mut
import o1.grid.*

class Area(val game: Adventure, val position: GridPos, val name: String, val description: String):

	private val containsItems = mut.Map[String, Item]()
	private val containsEnemies = mut.Buffer[Enemy]()
	
	private var playerInArea: Option[Player] = None

	def player = this.playerInArea
	
	def enter(player: Player) = this.playerInArea = Some(player)
	
	def leave() = this.playerInArea = None
	
	/** Returns all the enemies located in this area that are alive */
	def aliveEnemies = this.containsEnemies.filter( _.isAlive ).toVector

	def neighbour(direction: CompassDir) =
		val neighbouringPos = this.position.neighbor(direction)
		if this.game.allPositions.contains(neighbouringPos) then
			Some(this.game.elementAt(neighbouringPos))
		else
			None
		end if
	end neighbour

	def addItem(item: Item) =
		this.containsItems += item.name -> item
	end addItem

	def hasItem(itemName: String) = this.containsItems.contains(itemName)

	def removeItem(itemName: String) = this.containsItems.remove(itemName)

	def hasEnemy = this.aliveEnemies.nonEmpty

	def enemy(index: Int) = this.aliveEnemies.lift(index)

	def addEnemy(enemy: Enemy) =
		this.containsEnemies += enemy
	end addEnemy

	def addEnemies(enemies: Vector[Enemy]) =
		this.containsEnemies ++ enemies
	end addEnemies

	override def toString: String =
		val items =
			if this.containsItems.isEmpty then
				"There are no items here."
			else
				"You can see the following items:\n" + this.containsItems.values.map( value => s"- $value" ).mkString("\n")
		val enemies =
			if this.aliveEnemies.nonEmpty then
				"\n\nYou hear an enemy nearby... You cannot do anything in this area before beating it."
			else
				""
		s"Area: ${this.name} (${this.description})\n$items$enemies"

end Area

class Campsite(game: Adventure, position: GridPos) extends Area(game, position, "Campsite", "A small clearing in the woods where you're camping")

class Forest(game: Adventure, position: GridPos) extends Area(game, position, "Forest", "Dense woods")
