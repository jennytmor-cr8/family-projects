package com.family.fantasydimensions.gametest;

/** Select client gametests with the FD_TESTS environment variable (comma separated), default: all. */
final class Tests {
	private Tests() {
	}

	static boolean enabled(String name) {
		String sel = System.getenv("FD_TESTS");
		return sel == null || sel.isBlank() || sel.contains(name);
	}
}
