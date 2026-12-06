package view;

import java.awt.Color;
import java.awt.Font;

public class AppTheme {
    public static final Color SIDEBAR_BG      = new Color(0x12, 0x39, 0x58); // #123958
    public static final Color MAIN_BG         = new Color(244, 246, 249); 
    public static final Color PRIMARY         = new Color(0xFF, 0xB1, 0x4B); // #FFB14B (Màu cam vàng chấm tròn active)
    public static final Color ACTIVE_BG       = new Color(0x20, 0x56, 0x77); // #205677 (Màu khi mục được active)
    public static final Color HOVER_BG        = new Color(0x1A, 0x47, 0x6A); // Màu hover nhẹ
    public static final Color TEXT_PRIMARY    = Color.WHITE;                  // Chữ trắng sidebar
    public static final Color TEXT_SECONDARY  = new Color(180, 195, 210);     // Chữ phụ
   
    public static final Color BORDER          = new Color(225, 230, 238);     
    public static final Color BORDER_LINE     = new Color(0x2A, 0x55, 0x78);  
    
    public static final Color CARD_BG         = Color.WHITE;

    // Màu chữ & trạng thái chuẩn trên nền sáng (không ghi đè TEXT_PRIMARY của sidebar)
    public static final Color TEXT_DARK       = new Color(0x1E, 0x29, 0x3B);
    public static final Color TEXT_MUTED      = new Color(0x64, 0x74, 0x8B);
    public static final Color SOFT_BG         = new Color(0xF8, 0xFA, 0xFC);

    public static final Color STATUS_SUCCESS     = new Color(0x10, 0xB9, 0x81);
    public static final Color STATUS_SUCCESS_BG  = new Color(0xEC, 0xFD, 0xF5);
    public static final Color STATUS_WARNING     = new Color(0xD9, 0x77, 0x06);
    public static final Color STATUS_WARNING_BG  = new Color(0xFF, 0xFB, 0xEB);
    public static final Color STATUS_INFO        = new Color(0x0E, 0xA5, 0xE9);
    public static final Color STATUS_INFO_BG     = new Color(0xF0, 0xF9, 0xFF);
    public static final Color STATUS_DANGER      = new Color(0xEF, 0x44, 0x44);
    public static final Color STATUS_DANGER_BG   = new Color(0xFE, 0xF2, 0xF2);

    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_BOLD  = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_PLAIN = new Font("SansSerif", Font.PLAIN, 13);
}