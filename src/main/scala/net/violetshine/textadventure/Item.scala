package net.violetshine.textadventure

trait Item(val name: String, val displayName: String, val description: String):

	def use(player: Player, modifiers: Array[String]): String

	override def toString: String = s"[${this.name}] ${this.displayName} (${this.description})"

end Item

object Firewood extends Item("firewood", "Firewood", "A dry log of firewood"):

	def use(player: Player, modifiers: Array[String]): String = "You must take this item back to the campsite and drop it there."

end Firewood

object FlintAndSteel extends Item("flint", "Flint & Steel", "Great for lighting the firewood"):

	def use(player: Player, modifiers: Array[String]): String = "You must take this item back to the campsite and drop it there."

end FlintAndSteel

object Food extends Item("food", "Tin of Food", "This can be used to restore your health"):

	def use(player: Player, modifiers: Array[String]): String =
		player.remove(this.name)
		player.heal()
		s"You've consumed ${this.displayName}." + "\n" + "You're up to full health now."
	end use

end Food

object Sword extends Item("sword", "Sword", "This can be used to deal damage to an enemy"):

	def use(player: Player, modifiers: Array[String]): String =
		val area = player.location
		val game = player.game

		if area.aliveEnemies.isEmpty then
			"Luckily there's no enemy in sight to attack..."
		else
			val enemy = area.aliveEnemies.head
			val damageToEnemy = game.randomNumberGenerator.nextInt(enemy.health + 1) // This is *exclusive* of n
			val damageToPlayer = game.randomNumberGenerator.nextInt(2) // 0 or 1 HP of damage to the player (has health of 4)

			enemy.dealDamage(damageToEnemy)
			player.takeDamage(damageToPlayer)

			if player.isDead then
				"You attempt to attack the enemy but it's too strong and you don't survive the battle."
			else if !enemy.isAlive then
				s"You attack the enemy and beat it, congratulations! You have ${player.health}/${player.maxHealth} HP left."
			else
				s"You attack the enemy but it wasn't quite enough. You have ${player.health}/${player.maxHealth} HP left and the enemy has ${enemy.health}/${enemy.maxHealth}."
	end use

end Sword
