package rufood.model.users;

public class Courier extends User
{
    private String cpf;
    private boolean available;
    private double minDeliveryFee;
    private int maxVolume;
    
    public Courier() { }

    public Courier(String name, String email, String password, String phone, String cpf, boolean available, double minDeliveryFee, int maxVolume)
    {
        super(name, email, password, phone);
        this.cpf = cpf;
        this.available = available;
        this.minDeliveryFee = minDeliveryFee;
        this.maxVolume = maxVolume;
    }

    public String getCpf() { return cpf; }

    public boolean getAvailability() { return available; }

    public double getMinDeliveryFee() { return minDeliveryFee; }

    public int getMaxVolume() { return maxVolume; }

    public void setCpf(String cpf) { this.cpf = cpf; }

    public void setAvailability(boolean available) { this.available = available; }

    public void setMinDeliveryFee(double minDeliveryFee) { this.minDeliveryFee = minDeliveryFee; }

    public void setMaxVolume(int maxVolume) { this.maxVolume = maxVolume; } 

}
