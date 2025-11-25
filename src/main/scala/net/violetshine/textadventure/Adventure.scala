package net.violetshine.textadventure

import scala.util.Random
import collection.mutable as mut
import o1.grid.*

val campsitePos = GridPos(3, 3)

class Adventure extends Grid[Area](7, 7):
	
	val randomNumberGenerator = Random()

	private var campsite: Option[Area] = None

	private var adventurer: Option[Player] = None
	private var isStarted = false
	
	def started = isStarted

	def isWon = this.campsite.exists( campsite => campsite.hasItem(Firewood.name) && campsite.hasItem(FlintAndSteel.name) )

	def isLost = this.adventurer.exists( _.isDead )

	def isOver = this.isWon || this.isLost

	def gameOverMessage =
		if this.isWon then
			"You've successfully lit your campfire with the supplies you're now safely sleeping in your tent again. Congratulations, you've won the game!\nUse the command \"start\" to start a new game."
		else
			"You've lost the game! Game over!\nUse the command \"start\" to start a new game and try again."
		end if
	end gameOverMessage

	/** This message is displayed to the player when they start a new game */
	def welcomeMessage =
		"""You wake up in your tent in the middle of the night when you're camping in the forest.
			|You notice that your campfire has extinguished itself as it has run out of firewood and it's getting cold.
			|Your task is to find dry firewood in the forest as well as a flint and steel with which to relight the campfire.
			|Bring them both back to the campsite and drop them here to win the game.
			|
			|However, both of them have enemies guarding them. You must first find a sword in the forest and pick it up and then
			|use the "use sword" command with the sword in your inventory a few times before picking up either the firewood or
			|the flint and steel to beat the monster.
			|
			|Be careful, during the fight the enemy might also do some damage to you. It's thus a good idea to take the food
			|with you when you leave the campsite as it can be used to restore you to full health.
			|
			|Good luck!
			|
			|""".stripMargin
	end welcomeMessage
	
	def start(seed: Option[String] = None) =
		seed.flatMap( _.toLongOption ).foreach( longSeed => this.randomNumberGenerator.setSeed(longSeed) )

		val player = Player(this, campsitePos)

		val itemsToPlace = mut.Buffer[Item](Firewood, FlintAndSteel, Sword)
		val freeGridPositions = this.allPositions.filter( pos => pos != campsitePos )
		val randomPositions = this.randomNumberGenerator.shuffle(freeGridPositions).take(itemsToPlace.size)

		randomPositions.foreach( pos =>
			val item = itemsToPlace.remove(0)
			val area = this.elementAt(pos)

			area.addItem(item)

			if item == Firewood || item == FlintAndSteel then
				area.addEnemy(Enemy(4))
			end if
		)

		this.isStarted = true
		this.adventurer = Some(player)
		this.campsite = Some(this.elementAt(campsitePos))

		player.location.enter(player)

		this.welcomeMessage + this.asciiMap + "\n\n" + this.mapPlayer( _.location.toString )
	end start
	
	private def initialArea(x: Int, y: Int): Area =
		if x == campsitePos.x && y == campsitePos.y then
			val campsite = Campsite(this, campsitePos)
			campsite.addItem(Food)
			campsite
		else
			Forest(this, GridPos(x, y))
	end initialArea

	def initialElements =
		for
			y <- 0 until this.height
			x <- 0 until this.width
		yield initialArea(x, y)
	end initialElements

	def player = adventurer
	
	def mapPlayer(f: Player => String) = this.player.map(f).getOrElse("")

	private def mapCharacterAt(x: Int, y: Int): Char =
		val position = GridPos(x, y)
		if this.allPositions.contains(position) then
			val areaAt = this.elementAt(position)
			if areaAt.name == "Campsite" then
				if areaAt.player.isDefined then '⦻' else '○'
			else if areaAt.player.isDefined then
				'x'
			else
				' '
		else
			' '
	end mapCharacterAt

	def asciiMap =
		val rows = mut.Buffer[String]()
		val topBottomRow = "+" + "—".repeat(this.width) + "+"

		rows += topBottomRow
		for y <- 0 until this.height do
			var row = ""

			for x <- 0 until this.width do
				row += this.mapCharacterAt(x, y)

			row = s"|$row|"
			rows += row
		rows += topBottomRow
		rows += "Map key: ○ (campsite), x (you are here)"

		rows.mkString("\n")
	end asciiMap

end Adventure
