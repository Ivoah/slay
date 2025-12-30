import scala.math.Numeric

type Position = (x: Int, y: Int)
type Size = (w: Int, h: Int)

extension [T](t: (T, T))(using n: Numeric[T]) {
  def +(other: (T, T)): (T, T) = {
    import n.*
    (t._1 + other._1, t._2 + other._2)
  }

  def *(other: T): (T, T) = {
    import n.*
    (t._1*other, t._2*other)
  }
}

enum Direction {
  case Vertical
  case Horizontal
}

case class Layout(
  direction: Direction = Direction.Vertical,
  padding: (Int, Int) = (5, 5),
  gap: Int = 5
)

trait UIElement {
  def size: Size
  def draw(position: Position)(using DrawingContext): Unit
  // def elementUnder(position: Position): Option[UIElement] = {
  //   if (position.x >= 0 && position.x <= size.w && position.y >= 0 && position.y <= size.h) Some(this)
  //   else None
  // }
}

trait Container(layout: Layout, children: Seq[UIElement]) extends UIElement {
  def size: Size = {
    (layout.direction match {
      case Direction.Horizontal => (children.map(_.size.w).sum + math.max(children.length - 1, 0)*layout.gap, children.map(_.size.h).max)
      case Direction.Vertical => (children.map(_.size.w).max, children.map(_.size.h).sum + math.max(children.length - 1, 0)*layout.gap)
    }) + layout.padding*2
  }
  
  def draw(position: Position)(using ctx: DrawingContext): Unit = {
    children.foldLeft((0, 0)) { case (offset, child) =>
      child.draw(layout.padding + position + offset)
      layout.direction match {
         case Direction.Horizontal => offset + (child.size.w + layout.gap, 0)
         case Direction.Vertical => offset + (0, child.size.h + layout.gap)
       }
    }
  }

  // def elementUnder(position: Position): Option[UIElement] = {
  //   if (position.x >= 0 && position.x <= size.w && position.y >= 0 && position.y <= size.h) {
  //     children.find(_.).getOrElse(this)
  //   }
  //   else None
  // }
}

case class HBox(children: UIElement*) extends Container(Layout(Direction.Horizontal), children)
case class VBox(children: UIElement*) extends Container(Layout(Direction.Vertical), children)

case class Rect(override val size: Size, color: Color) extends UIElement {
  override def draw(position: Position)(using ctx: DrawingContext): Unit = {
    ctx.withColor(color) {
      ctx.drawRectangle(position.x, position.y, size.w, size.h)
    }
  }
}
