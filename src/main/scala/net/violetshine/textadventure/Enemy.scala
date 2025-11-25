package net.violetshine.textadventure

class Enemy(val maxHealth: Int):

	private var healthRemaining = maxHealth

	def health = this.healthRemaining

	def isAlive = this.healthRemaining > 0

	def dealDamage(amount: Int) =
		this.healthRemaining = math.max(this.healthRemaining - amount, 0)
	end dealDamage

	override def toString: String = s"Enemy ($health/$maxHealth remaining)"

end Enemy
