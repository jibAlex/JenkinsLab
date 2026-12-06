import edu.csusm.SpaceCraft;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

//public class TelemetryTest {

    @Test
    public void testInitialTelemetry() {
        SpaceCraft craft = new SpaceCraft();
        craft.init();

        JsonObject telemetry = JsonParser
                .parseString(craft.getTelemetryJson())
                .getAsJsonObject();

        assertEquals(1000,
                telemetry.get("altitude").getAsInt());

        assertEquals(500,
                telemetry.get("fuelRemaining").getAsInt());

        assertEquals(70,
                telemetry.get("velocity").getAsInt());

        assertEquals(0,
                telemetry.get("timeElapsed").getAsInt());

        assertEquals(0,
                telemetry.get("burnRate").getAsInt());
    }
}