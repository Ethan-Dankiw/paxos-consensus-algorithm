package core.utils.map;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mockStatic;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import net.ethandankiw.core.utils.MapUtils;

class SplitLinesTest {

	@Test
	void testSplitLinesSuccess() {
		List<String> lines = List.of("key1:value1", "key2 : value2");
		Map<String, String> result = MapUtils.splitLines(lines, ":");
		Assertions.assertEquals(2, result.size());
		Assertions.assertEquals("value1", result.get("key1"));
		Assertions.assertEquals("value2", result.get("key2"));
	}


	@Test
	void testSplitLinesWithInvalidLine() {
		List<String> lines = List.of("key1:value1", "no-delimiter");
		Map<String, String> result = MapUtils.splitLines(lines, ":");
		Assertions.assertEquals(1, result.size());
	}


	@Test
	void testSplitLinesAllInvalidLines() {
		List<String> lines = List.of("nodewithoutseparator", "anotherbadline");
		Map<String, String> result = MapUtils.splitLines(lines, ":");
		Assertions.assertTrue(result.isEmpty());
	}


	@Test
	void splitLinesNullLinesThrows() {
		// calling with null should trigger the generated null-check path
		Assertions.assertThrows(Throwable.class, () -> MapUtils.splitLines(null, ":"));
		Assertions.assertThrows(Throwable.class, () -> MapUtils.splitLines(List.of("k:v"), null));
	}


	@Test
	void testSplitLinesAllInvalid() {
		List<String> lines = List.of("badline1", "badline2");
		Map<String, String> result = MapUtils.splitLines(lines, ":");
		Assertions.assertTrue(result.isEmpty());
	}


	@Test
	void testSplitLinesEmptyList() {
		Map<String, String> result = MapUtils.splitLines(Collections.emptyList(), ":");
		Assertions.assertTrue(result.isEmpty());
	}
}