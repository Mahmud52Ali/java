package coursehub.practice6.strings;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReportBuilderTest {
    @Test
    void bothBuildersProduceSameText() {
        assertEquals(ReportBuilder.buildWithPlus(100), ReportBuilder.buildWithStringBuilder(100));
    }
}
