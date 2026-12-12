package io.github.worldsmiths.prismatrix.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.github.worldsmiths.core.ui.FakeUiKit;
import org.junit.jupiter.api.Test;

class WorldSelectTest {

    @Test
    void buildExposesLevelButtons01Through05AndBack() {
        FakeUiKit kit = new FakeUiKit();
        seedMeasures(kit);

        WorldSelect.WorldLeaves leaves = WorldSelect.build(kit);

        for (int i = 1; i <= 5; i++) {
            String id = WorldSelect.levelId(i);
            assertNotNull(leaves.levelButton(i), id);
            assertEquals(id, leaves.levelButton(i).id());
        }
        assertEquals(WorldSelect.ID_BACK, leaves.back.id());
    }

    @Test
    void levelPathForMenuIdMapsPackagedW1Json() {
        assertEquals("levels/w1/01.json", WorldSelect.levelPathForMenuId(WorldSelect.levelId(1)));
        assertEquals("levels/w1/05.json", WorldSelect.levelPathForMenuId(WorldSelect.levelId(5)));
        assertEquals(null, WorldSelect.levelPathForMenuId(WorldSelect.ID_BACK));
    }

    private static void seedMeasures(FakeUiKit kit) {
        kit.seedMeasureAdvance(WorldSelect.TITLE_TEXT, 96f);
        kit.seedMeasureAdvance(WorldSelect.LABEL_BACK, 40f);
        for (int i = 1; i <= 5; i++) {
            kit.seedMeasureAdvance(WorldSelect.levelLabel(i), 32f);
        }
    }
}