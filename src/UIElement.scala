case class Position(x: Int, y: Int) {
  def +(other: Position): Position = Position(x + other.x, y + other.y)
}
case class Size(w: Int, h: Int)

case class Properties()

trait UIElement {
  def size: Size
  def draw(position: Position)(using DrawingContext): Unit
}

case class HBox(children: UIElement*) extends UIElement {
	def size: Size = Size(
		children.map(_.size.w).sum,
		children.map(_.size.h).max
	)

	def draw(position: Position)(using ctx: DrawingContext): Unit = {
		var leftOffset = position.x
		for (child <- children) {
			child.draw(position + Position(leftOffset, 0))
			leftOffset += child.size.w
		}
	}
}

case class VBox(children: UIElement*) extends UIElement {
	def size: Size = Size(
		children.map(_.size.w).max,
		children.map(_.size.h).sum
	)

	def draw(position: Position)(using ctx: DrawingContext): Unit = {
		var topOffset = position.y
		for (child <- children) {
			child.draw(position + Position(0, topOffset))
			topOffset += child.size.h
		}
	}
}

case class Rect(size: Size, color: Color) extends UIElement {
  def draw(position: Position)(using ctx: DrawingContext): Unit = {
    ctx.withTranslation((position.x, position.y)) {
      ctx.withColor(color) {
        ctx.drawRectangle(0, 0, size.w, size.h)
      }
    }
  }
}
