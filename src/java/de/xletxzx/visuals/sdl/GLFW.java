//#file MC >= 26.3
package de.xletxzx.visuals.sdl;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.sdl.SDLKeyboard;
import org.lwjgl.sdl.SDLMouse;

/**
 * Minecraft 26.3 uses SDL for the window, the keyboard and the mouse, GLFW is gone. The mod (and its config) keeps the
 * GLFW key codes in every version - this class has the same names and translates them (swaps.txt of 26.3 points here).
 */
public final class GLFW {
    private GLFW() {}

    public static final int GLFW_PRESS = 1, GLFW_FOCUSED = 0x00020001, GLFW_KEY_UNKNOWN = -1, GLFW_KEY_LAST = 348,
        GLFW_MOUSE_BUTTON_LEFT = 0, GLFW_MOUSE_BUTTON_RIGHT = 1, GLFW_MOUSE_BUTTON_MIDDLE = 2;
    public static final int GLFW_KEY_SPACE = 32;
    public static final int GLFW_KEY_APOSTROPHE = 39;
    public static final int GLFW_KEY_COMMA = 44;
    public static final int GLFW_KEY_MINUS = 45;
    public static final int GLFW_KEY_PERIOD = 46;
    public static final int GLFW_KEY_SLASH = 47;
    public static final int GLFW_KEY_0 = 48;
    public static final int GLFW_KEY_1 = 49;
    public static final int GLFW_KEY_2 = 50;
    public static final int GLFW_KEY_3 = 51;
    public static final int GLFW_KEY_4 = 52;
    public static final int GLFW_KEY_5 = 53;
    public static final int GLFW_KEY_6 = 54;
    public static final int GLFW_KEY_7 = 55;
    public static final int GLFW_KEY_8 = 56;
    public static final int GLFW_KEY_9 = 57;
    public static final int GLFW_KEY_SEMICOLON = 59;
    public static final int GLFW_KEY_EQUAL = 61;
    public static final int GLFW_KEY_A = 65;
    public static final int GLFW_KEY_B = 66;
    public static final int GLFW_KEY_C = 67;
    public static final int GLFW_KEY_D = 68;
    public static final int GLFW_KEY_E = 69;
    public static final int GLFW_KEY_F = 70;
    public static final int GLFW_KEY_G = 71;
    public static final int GLFW_KEY_H = 72;
    public static final int GLFW_KEY_I = 73;
    public static final int GLFW_KEY_J = 74;
    public static final int GLFW_KEY_K = 75;
    public static final int GLFW_KEY_L = 76;
    public static final int GLFW_KEY_M = 77;
    public static final int GLFW_KEY_N = 78;
    public static final int GLFW_KEY_O = 79;
    public static final int GLFW_KEY_P = 80;
    public static final int GLFW_KEY_Q = 81;
    public static final int GLFW_KEY_R = 82;
    public static final int GLFW_KEY_S = 83;
    public static final int GLFW_KEY_T = 84;
    public static final int GLFW_KEY_U = 85;
    public static final int GLFW_KEY_V = 86;
    public static final int GLFW_KEY_W = 87;
    public static final int GLFW_KEY_X = 88;
    public static final int GLFW_KEY_Y = 89;
    public static final int GLFW_KEY_Z = 90;
    public static final int GLFW_KEY_LEFT_BRACKET = 91;
    public static final int GLFW_KEY_BACKSLASH = 92;
    public static final int GLFW_KEY_RIGHT_BRACKET = 93;
    public static final int GLFW_KEY_GRAVE_ACCENT = 96;
    public static final int GLFW_KEY_WORLD_2 = 162;
    public static final int GLFW_KEY_ESCAPE = 256;
    public static final int GLFW_KEY_ENTER = 257;
    public static final int GLFW_KEY_TAB = 258;
    public static final int GLFW_KEY_BACKSPACE = 259;
    public static final int GLFW_KEY_INSERT = 260;
    public static final int GLFW_KEY_DELETE = 261;
    public static final int GLFW_KEY_RIGHT = 262;
    public static final int GLFW_KEY_LEFT = 263;
    public static final int GLFW_KEY_DOWN = 264;
    public static final int GLFW_KEY_UP = 265;
    public static final int GLFW_KEY_PAGE_UP = 266;
    public static final int GLFW_KEY_PAGE_DOWN = 267;
    public static final int GLFW_KEY_HOME = 268;
    public static final int GLFW_KEY_END = 269;
    public static final int GLFW_KEY_CAPS_LOCK = 280;
    public static final int GLFW_KEY_SCROLL_LOCK = 281;
    public static final int GLFW_KEY_NUM_LOCK = 282;
    public static final int GLFW_KEY_PRINT_SCREEN = 283;
    public static final int GLFW_KEY_PAUSE = 284;
    public static final int GLFW_KEY_F1 = 290;
    public static final int GLFW_KEY_F2 = 291;
    public static final int GLFW_KEY_F3 = 292;
    public static final int GLFW_KEY_F4 = 293;
    public static final int GLFW_KEY_F5 = 294;
    public static final int GLFW_KEY_F6 = 295;
    public static final int GLFW_KEY_F7 = 296;
    public static final int GLFW_KEY_F8 = 297;
    public static final int GLFW_KEY_F9 = 298;
    public static final int GLFW_KEY_F10 = 299;
    public static final int GLFW_KEY_F11 = 300;
    public static final int GLFW_KEY_F12 = 301;
    public static final int GLFW_KEY_F13 = 302;
    public static final int GLFW_KEY_F14 = 303;
    public static final int GLFW_KEY_F15 = 304;
    public static final int GLFW_KEY_F16 = 305;
    public static final int GLFW_KEY_F17 = 306;
    public static final int GLFW_KEY_F18 = 307;
    public static final int GLFW_KEY_F19 = 308;
    public static final int GLFW_KEY_F20 = 309;
    public static final int GLFW_KEY_F21 = 310;
    public static final int GLFW_KEY_F22 = 311;
    public static final int GLFW_KEY_F23 = 312;
    public static final int GLFW_KEY_F24 = 313;
    public static final int GLFW_KEY_KP_0 = 320;
    public static final int GLFW_KEY_KP_1 = 321;
    public static final int GLFW_KEY_KP_2 = 322;
    public static final int GLFW_KEY_KP_3 = 323;
    public static final int GLFW_KEY_KP_4 = 324;
    public static final int GLFW_KEY_KP_5 = 325;
    public static final int GLFW_KEY_KP_6 = 326;
    public static final int GLFW_KEY_KP_7 = 327;
    public static final int GLFW_KEY_KP_8 = 328;
    public static final int GLFW_KEY_KP_9 = 329;
    public static final int GLFW_KEY_KP_DECIMAL = 330;
    public static final int GLFW_KEY_KP_DIVIDE = 331;
    public static final int GLFW_KEY_KP_MULTIPLY = 332;
    public static final int GLFW_KEY_KP_SUBTRACT = 333;
    public static final int GLFW_KEY_KP_ADD = 334;
    public static final int GLFW_KEY_KP_ENTER = 335;
    public static final int GLFW_KEY_KP_EQUAL = 336;
    public static final int GLFW_KEY_LEFT_SHIFT = 340;
    public static final int GLFW_KEY_LEFT_CONTROL = 341;
    public static final int GLFW_KEY_LEFT_ALT = 342;
    public static final int GLFW_KEY_LEFT_SUPER = 343;
    public static final int GLFW_KEY_RIGHT_SHIFT = 344;
    public static final int GLFW_KEY_RIGHT_CONTROL = 345;
    public static final int GLFW_KEY_RIGHT_ALT = 346;
    public static final int GLFW_KEY_RIGHT_SUPER = 347;
    public static final int GLFW_KEY_MENU = 348;

    /** {GLFW code, SDL scancode} - both mean the place of the key on the keyboard. */
    private static final int[][] CODES = {
        {32, 44}, {39, 52}, {44, 54}, {45, 45}, {46, 55}, {47, 56}, {48, 39}, {49, 30}, {50, 31}, {51, 32}, {52, 33}, {53, 34},
        {54, 35}, {55, 36}, {56, 37}, {57, 38}, {59, 51}, {61, 46}, {65, 4}, {66, 5}, {67, 6}, {68, 7}, {69, 8}, {70, 9},
        {71, 10}, {72, 11}, {73, 12}, {74, 13}, {75, 14}, {76, 15}, {77, 16}, {78, 17}, {79, 18}, {80, 19}, {81, 20}, {82, 21},
        {83, 22}, {84, 23}, {85, 24}, {86, 25}, {87, 26}, {88, 27}, {89, 28}, {90, 29}, {91, 47}, {92, 49}, {93, 48}, {96, 53},
        {162, 100}, {256, 41}, {257, 40}, {258, 43}, {259, 42}, {260, 73}, {261, 76}, {262, 79}, {263, 80}, {264, 81}, {265, 82}, {266, 75},
        {267, 78}, {268, 74}, {269, 77}, {280, 57}, {281, 71}, {282, 83}, {283, 70}, {284, 72}, {290, 58}, {291, 59}, {292, 60}, {293, 61},
        {294, 62}, {295, 63}, {296, 64}, {297, 65}, {298, 66}, {299, 67}, {300, 68}, {301, 69}, {302, 104}, {303, 105}, {304, 106}, {305, 107},
        {306, 108}, {307, 109}, {308, 110}, {309, 111}, {310, 112}, {311, 113}, {312, 114}, {313, 115}, {320, 98}, {321, 89}, {322, 90}, {323, 91},
        {324, 92}, {325, 93}, {326, 94}, {327, 95}, {328, 96}, {329, 97}, {330, 99}, {331, 84}, {332, 85}, {333, 86}, {334, 87}, {335, 88},
        {336, 103}, {340, 225}, {341, 224}, {342, 226}, {343, 227}, {344, 229}, {345, 228}, {346, 230}, {347, 231}, {348, 101}};
    private static final int[] TO_SDL = new int[GLFW_KEY_LAST + 1], FROM_SDL = new int[512];
    static {
        java.util.Arrays.fill(FROM_SDL, GLFW_KEY_UNKNOWN);
        for (int[] c : CODES) { TO_SDL[c[0]] = c[1]; FROM_SDL[c[1]] = c[0]; }
    }

    /** GLFW key code -> the code Minecraft 26.3 uses. */
    public static int toSdl(int key) {
        int s = key < 0 || key > GLFW_KEY_LAST ? 0 : TO_SDL[key];
        return s == 0 ? InputConstants.UNKNOWN.getValue() : s;
    }

    /** Key code of Minecraft 26.3 -> GLFW key code (-1 = not known). */
    public static int fromSdl(int scancode) { return scancode < 0 || scancode >= FROM_SDL.length ? GLFW_KEY_UNKNOWN : FROM_SDL[scancode]; }

    /** Mouse button of 26.3 (1 left, 2 middle, 3 right, 4 ...) -> GLFW (0 left, 1 right, 2 middle, 3 ...). */
    public static int mouse(int button) { return button == 2 ? 2 : button == 3 ? 1 : button - 1; }

    private static long window() { return net.minecraft.client.Minecraft.getInstance().getWindow().handle(); }
    public static long glfwGetCurrentContext() { return window(); }

    public static int glfwGetKey(long window, int key) {
        int s = key < 0 || key > GLFW_KEY_LAST ? 0 : TO_SDL[key];
        return s != 0 && InputConstants.isKeyDown(s) ? GLFW_PRESS : 0;
    }

    public static int glfwGetMouseButton(long window, int button) {
        int sdl = button == 0 ? 1 : button == 1 ? 3 : button == 2 ? 2 : button + 1;
        return (SDLMouse.SDL_GetMouseState(null, null) & (1 << (sdl - 1))) != 0 ? GLFW_PRESS : 0;
    }

    /** Name of the key on this keyboard layout, null for keys without a letter (like GLFW). */
    public static String glfwGetKeyName(int key, int scancode) {
        if (key < GLFW_KEY_APOSTROPHE || key > GLFW_KEY_WORLD_2 && key < GLFW_KEY_KP_0 || key > GLFW_KEY_KP_EQUAL) return null;
        int s = TO_SDL[key];
        if (s == 0) return null;
        String n = SDLKeyboard.SDL_GetKeyName(SDLKeyboard.SDL_GetKeyFromScancode(s, (short) 0, false));
        return n == null || n.isEmpty() ? null : n.toLowerCase(java.util.Locale.ROOT);
    }

    public static int glfwGetWindowAttrib(long window, int what) {
        return what == GLFW_FOCUSED && !net.minecraft.client.Minecraft.getInstance().getWindow().isFocused() ? 0 : 1;
    }
}
