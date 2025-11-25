package net.violetshine.textadventure

import collection.mutable as mut
import o1.grid.GridPos

class Player(val game: Adventure, startingPos: GridPos):

	val maxHealth = 4
	private var currentHealth = maxHealth // Starts at max health

	private var currentLocation = this.game.elementAt(startingPos)
	private val inventoryMap = mut.Map[String, Item]()

	def health = this.currentHealth
	def isDead = this.health <= 0

	def takeDamage(damage: Int) =
		this.currentHealth = math.max(this.currentHealth - damage, 0)
	end takeDamage

	def heal() =
		this.currentHealth = this.maxHealth
	end heal

	def location = currentLocation

	def go(directionText: String): String =
		util.compassDirFromText(directionText) match
			case Some(direction) =>
				val destination = this.location.neighbour(direction)
				if destination.isDefined then
					val oldLocation = this.currentLocation
					this.currentLocation = destination.getOrElse(this.currentLocation)
					oldLocation.leave()
					this.currentLocation.enter(this)
					s"${this.game.asciiMap}\n\nYou go ${direction.toString.toLowerCase}.\n\n${this.currentLocation}"
				else
					"You can't go in that direction."
			case None => s"The direction \"$directionText\" wasn't recognised as a valid direction."
		end match
	end go

	def has(itemName: String) = this.inventoryMap.contains(itemName)

	def get(itemName: String) =
		if this.currentLocation.hasEnemy then
			this.takeDamage(2)

			val line1 = s"You look around for $itemName but the enemy here notices you and attacks you, dealing 2 HP of damage."
			val line2 =
				if this.isDead then
					"You run out of HP and die."
				else
					s"You still have ${this.health}/${this.maxHealth} HP left."

			line1 + "\n" + line2
		else
			this.currentLocation.removeItem(itemName) match
				case Some(item) =>
					this.inventoryMap += itemName -> item
					s"You pick up ${item.displayName}."
				case None => s"There is no $itemName here to pick up."
			end match
	end get

	def remove(itemName: String) = this.inventoryMap.remove(itemName)

	def drop(itemName: String) =
		val droppedItem = this.remove(itemName)
		droppedItem match
			case Some(item) =>
				this.location.addItem(item)
				s"You drop ${item.displayName}."
			case None =>
				"You don't have that!"
		end match
	end drop

	def use(itemName: String, modifiers: Array[String]) =
		this.inventoryMap.get(itemName) match
			case Some(item) => item.use(this, modifiers)
			case None => "You don't have that in your inventory!"
		end match
	end use

	override def toString: String =
		val inventory =
			if this.inventoryMap.nonEmpty then
				"Carrying:\n" + this.inventoryMap.values.map( value => s"- $value" ).mkString("\n")
			else
				"Your inventory is empty."
		s"-- Player --\nHP: ${this.health}/${this.maxHealth}\n$inventory"

end Player
