package logistics;

import java.io.IOException;

public final class ShipmentJobService {
    private final ErrorReporter errors;

    public ShipmentJobService(ErrorReporter errors) {
        this.errors = errors;
    }

    public String run(ShipmentEvent event, ProofOfDelivery proof) throws IOException, InterruptedException {
        if (!event.shipmentId().equals(proof.shipmentId())) {
            String key = "shipment-pod-mismatch:" + event.shipmentId();
            errors.capture("Shipment job failed", "Proof of delivery belongs to another shipment", key,
                    "IllegalStateException: shipment and proof mismatch");
            return "ALERTED";
        }
        return "ACCEPTED";
    }
}
