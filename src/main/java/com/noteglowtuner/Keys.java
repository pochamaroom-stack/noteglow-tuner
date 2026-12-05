package com.noteglowtuner;

import org.lwjgl.glfw.GLFW;

/** キー入力の判定（GLFWを直接使う。メインスレッドから呼ぶこと）。 */
public final class Keys {
	private Keys() {}

	public static boolean ctrlDown() {
		long window = GLFW.glfwGetCurrentContext();
		if (window == 0L) return false;
		return GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
				|| GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
	}
}
