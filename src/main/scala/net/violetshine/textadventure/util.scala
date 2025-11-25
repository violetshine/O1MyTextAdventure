package net.violetshine.textadventure

import o1.grid.*

object util:

	def compassDirFromText(text: String): Option[CompassDir] =
		import o1.grid.CompassDir.*

		text.toUpperCase.trim match
			case "N" => Some(North)
			case "NORTH" => Some(North)
			case "UP" => Some(North)

			case "E" => Some(East)
			case "EAST" => Some(East)
			case "RIGHT" => Some(East)

			case "S" => Some(South)
			case "SOUTH" => Some(South)
			case "DOWN" => Some(South)

			case "W" => Some(West)
			case "WEST" => Some(West)
			case "LEFT" => Some(West)

			case other: String => None
		end match
	end compassDirFromText

end util
