package se.lionsinvests.recipes.renderer;

import lombok.extern.java.Log;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.lionsinvests.recipes.sdk.Unit;
import se.lionsinvests.recipes.sdk.unitconversion.SwedishUnitTranslator;
import se.lionsinvests.recipes.sdk.unitconversion.UnitTranslator;
import se.lionsinvests.recipes.sdk.unitconversion.UnitUtil;
import se.lionsinvests.recipes.sdk.unitconversion.WeightUnitConverter;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@Log
public class UnitConverterTest {

    private UnitHtmlRenderer unitConverter;
    @BeforeEach
    public void before() {
        UnitTranslator unitTranslator = new SwedishUnitTranslator();
        List<String> supportedIngredients = new ArrayList<>();
        unitConverter = new UnitHtmlRenderer(unitTranslator, supportedIngredients);
    }
    @Test
    public void testSentence() {

        String sentence = "Koka upp 2 st citroner, 0.5 krm sten, 3 krm salt, 1 dl vatten, 3msk vinäger och 1 schalottenlök. Reducera till ca 1 msk återstår. 10x10 cm";
        String actual = unitConverter.reformatQuantitiesAndUnits(sentence);

        String expected = "Koka upp " +
                "<span class=\"quantity\" data-qty=\"2\" data-unit=\"QUANTITY\">2 st</span> citroner, " +
                "<span class=\"quantity\" data-qty=\"0.5\" data-unit=\"PINCH\" data-ml=\"0.15\">0,5 kryddmått (0,15 ml)</span> sten, " +
                "<span class=\"quantity\" data-qty=\"3\" data-unit=\"PINCH\" data-ml=\"0.9\">3 kryddmått (0,9 ml)</span> salt, " +
                "<span class=\"quantity\" data-qty=\"1\" data-unit=\"DECILITRE\" data-ml=\"100\">1 deciliter (100 ml)</span> vatten, " +
                "<span class=\"quantity\" data-qty=\"3\" data-unit=\"TABLESPOON\" data-ml=\"45\">3 matskedar (45 ml)</span> vinäger " +
                "och 1 schalottenlök. Reducera till ca " +
                "<span class=\"quantity\" data-qty=\"1\" data-unit=\"TABLESPOON\" data-ml=\"15\">1 matsked (15 ml)</span> återstår. 10x10 cm";
        assertEquals(expected, actual);
        log.info(sentence);
        log.info(actual);
    }

    @Test
    public void testDecimals() {
        boolean result = UnitUtil.hasMoreThanOneDecimal(0.9);
        assertFalse(result);

        result = UnitUtil.hasMoreThanOneDecimal(0);
        assertFalse(result);

        result = UnitUtil.hasMoreThanOneDecimal(0.91);
        Assertions.assertTrue(result);
    }

    @Test
    public void testUnits() {
        String result = WeightUnitConverter.getVolume(0.5, Unit.PINCH);
        assertEquals("0,15 ml", result);

        result = WeightUnitConverter.getVolume(3, Unit.PINCH);
        assertEquals("0,9 ml", result);
    }

    @Test
    public void testTime() {
        String actual = unitConverter.reformatTimes("20 min.");
        assertEquals("<span class=\"time\">20 min</span>.", actual);

        actual = unitConverter.reformatTimes("20 minutes.");
        assertEquals("<span class=\"time\">20 minutes</span>.", actual);

        actual = unitConverter.reformatTimes("20 minuter ");
        assertEquals("<span class=\"time\">20 minuter</span> ", actual);
    }

    @Test
    public void testTemperature() {
        String actual = unitConverter.reformatTemperature("200 C.");
        assertEquals("<span class=\"temperature\">200 C</span>.", actual);

        actual = unitConverter.reformatTemperature("200 Celsius.");
        assertEquals("<span class=\"temperature\">200 Celsius</span>.", actual);

        actual = unitConverter.reformatTemperature("200 F ");
        assertEquals("<span class=\"temperature\">200 F</span> ", actual);
    }

    @Test
    public void testIngredientUnitAmount() {

        UnitTranslator unitTranslator = new SwedishUnitTranslator();
        List<String> supportedIngredients = new ArrayList<>();
        supportedIngredients.add("vatten");
        supportedIngredients.add("vinäger");
        unitConverter = new UnitHtmlRenderer(unitTranslator, supportedIngredients);

        String sentence = "0.5 krm sten, 3 krm salt, 1 dl vatten, 3 msk vinäger.";
        String actual = unitConverter.reformatQuantitiesAndUnits(sentence);

        String expected =
                "<span class=\"quantity\" data-qty=\"0.5\" data-unit=\"PINCH\" data-ml=\"0.15\">0,5 kryddmått (0,15 ml)</span> sten, " +
                "<span class=\"quantity\" data-qty=\"3\" data-unit=\"PINCH\" data-ml=\"0.9\">3 kryddmått (0,9 ml)</span> salt, " +
                "<span class=\"quantity\" data-qty=\"1\" data-unit=\"DECILITRE\" data-grams=\"100\" data-ml=\"100\">1 deciliter (100 ml, 100 g)</span> <span class=\"ingredientName\">vatten</span>, " +
                "<span class=\"quantity\" data-qty=\"3\" data-unit=\"TABLESPOON\" data-grams=\"45\" data-ml=\"45\">3 matskedar (45 ml, 45 g)</span> <span class=\"ingredientName\">vinäger</span>.";
        assertEquals(expected, actual);
        log.info(sentence);
        log.info(actual);
    }

    @Test
    public void shouldTranslateCorrectly() {
        String actual = unitConverter.reformatTimes("20 min.");
        assertEquals("<span class=\"time\">20 min</span>.", actual);

        actual = unitConverter.reformatTimes("20 minutes.");
        assertEquals("<span class=\"time\">20 minutes</span>.", actual);

        actual = unitConverter.reformatTimes("20 minuter ");
        assertEquals("<span class=\"time\">20 minuter</span> ", actual);
    }
}
