package com.jaywithabeanie.enhancedcoppergolems;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GolemConfigTest {
	@Test
	void defaultsAreUnchangedBySanitize() {
		GolemConfig config = new GolemConfig();
		config.sanitize();
		assertEquals(16, config.maxCarried);
	}

	@Test
	void outOfRangeValuesAreClamped() {
		GolemConfig config = new GolemConfig();
		config.maxCarried = 0;
		config.sanitize();
		assertEquals(1, config.maxCarried);
		config.maxCarried = 500;
		config.sanitize();
		assertEquals(64, config.maxCarried);
	}
}
