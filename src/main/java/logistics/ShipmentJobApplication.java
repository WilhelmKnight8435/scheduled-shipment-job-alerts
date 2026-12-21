package logistics;

public final class ShipmentJobApplication {
    public static void main(String[] args) throws Exception {
        String key = System.getenv("INFRAI_API_KEY");
        if (key == null || key.isBlank()) throw new IllegalStateException("INFRAI_API_KEY is required");
        ShipmentJobService service = new ShipmentJobService(new InfraiErrorsClient(key));
        String result = service.run(
                new ShipmentEvent("SHP-1042", "DELIVERED", "2026-10-23T09:15:00Z"),
                new ProofOfDelivery("SHP-1042", "pod-SHP-1042.pdf", "sha256:example"));
        System.out.println(result);
    }
}
