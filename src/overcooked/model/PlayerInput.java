package overcooked.model;

/**
 * Lệnh của một người chơi trong một khung hình. Tầng model không biết gì về
 * bàn phím, nhờ vậy có thể thay bằng tay cầm, socket hay bot khi kiểm thử.
 *
 * @param interact chỉ true đúng khung hình vừa bấm (cầm / đặt)
 * @param work     true khi đang giữ phím (thái)
 */
public record PlayerInput(boolean up, boolean down, boolean left, boolean right,
                          boolean interact, boolean work) {

    public static final PlayerInput NONE = new PlayerInput(false, false, false, false, false, false);
}
