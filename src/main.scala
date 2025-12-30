import scala.swing
import scala.swing.event.*
import java.awt.RenderingHints

@main
def main(args: String*): Unit = {
  val mainFrame = new swing.MainFrame() {
    contents = new swing.Component {

      private val root = HBox(
        Rect((32, 32), Color.RED),
        VBox(
          Rect((64, 64), Color.RED),
          HBox(
            Rect((32, 32), Color.BLACK),
            Rect((64, 64), Color.GREEN)
          ),
          Rect((64, 64), Color.BLUE)
        ),
        Rect((32, 32), Color.BLUE)
      )

      private val BACKGROUND = java.awt.Color(252, 245, 229)
      override def paintComponent(g: swing.Graphics2D): Unit = {
        given Graphics2DDrawingContext(g)
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.setBackground(BACKGROUND)
        g.clearRect(0, 0, g.getClipBounds().width, g.getClipBounds().height)

        root.draw(0, 0)
      }

      mouse.clicks.reactions += {
        case MousePressed(source, point, modifiers, clicks, triggersPopup) =>
          println(s"Clicked: $point")
          // println(root.elementUnder(point.x, point.y))
      }
      listenTo(mouse.clicks)

      keys.reactions += {
        case e => println(e)
      }
      listenTo(keys)

      focusable = true
      preferredSize = new swing.Dimension(640, 480)
    }
  }
  mainFrame.visible = true
}
