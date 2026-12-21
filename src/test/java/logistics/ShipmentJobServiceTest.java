package logistics;

public final class ShipmentJobServiceTest {
    public static void main(String[] args) throws Exception {
        ShipmentJobService service = new ShipmentJobService((title, message, fingerprint, exception) -> {
            throw new AssertionError("capture must not run for a valid shipment");
        });
        String result = service.run(
                new ShipmentEvent("SHP-1", "DELIVERED", "2026-10-23T09:15:00Z"),
                new ProofOfDelivery("SHP-1", "pod.pdf", "sha256:test"));
        if (!"ACCEPTED".equals(result)) throw new AssertionError(result);
        System.out.println("business decision: ACCEPTED");
    }
}
