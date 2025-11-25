package net.violetshine.textadventure

enum Direction(val direction: String):

	case North extends Direction("NORTH")
	case East extends Direction("EAST")
	case South extends Direction("SOUTH")
	case West extends Direction("WEST")

	override def toString: String = this.direction.toLowerCase

end Direction

object Direction:

	def directionFromText(text: String): Option[Direction] =
		text.toUpperCase.trim match
			case "N" => Some(Direction.North)
			case "NORTH" => Some(Direction.North)
			case "UP" => Some(Direction.North)

			case "E" => Some(Direction.East)
			case "EAST" => Some(Direction.East)
			case "RIGHT" => Some(Direction.East)

			case "S" => Some(Direction.South)
			case "SOUTH" => Some(Direction.South)
			case "DOWN" => Some(Direction.South)

			case "W" => Some(Direction.West)
			case "WEST" => Some(Direction.West)
			case "LEFT" => Some(Direction.West)

			case other: String => None
		end match
	end directionFromText

end Direction
