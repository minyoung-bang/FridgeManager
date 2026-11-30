package fridge;

public class FoodItem {
    //식재료 정보
    private String name;
    private String category;

    private int quantity;
    private String unit;

    private String location;
    private String expirationDate;

    //생성자
    public FoodItem(String name, String category, int quantity, String unit, String location, String expirationDate) {
        this.name = name;
        this.category = category;

        this.quantity = quantity;
        this.unit = unit;

        this.location = location;
        this.expirationDate = expirationDate;
    }

    //정보 조회
    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
    }

    public String getLocation() {
        return location;
    }

    public String getExpirationDate() {
        return expirationDate;
    }

    //정보 변경
    public void setName(String name) {
        this.name = name;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setExpirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
    }

    //목록 표시 형식
    @Override
    public String toString() {
        String text = name + " / " + category + " / " + quantity + unit + " / " + location + " / 소비기한: " + expirationDate;

        if (quantity == 0) {
            text = text + " / 소진";
        }

        return text;
    }
}
