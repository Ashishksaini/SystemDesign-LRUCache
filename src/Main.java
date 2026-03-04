import service.LRUService;

public class Main {
    public static void main(String[] args) {
        LRUService service = new LRUService(4);
        service.put(10,10);
        service.put(0,-1);
        service.put(11,-1);
        System.out.println(service.get(10));
        service.put(-1,199);
        System.out.println(service.get(-1));
        System.out.println(service.get(109));
    }
}