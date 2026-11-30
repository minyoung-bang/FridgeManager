package fridge;

import java.util.ArrayList;
import java.util.Calendar;

public class FoodManager {
    //식재료 목록
    private ArrayList<FoodItem> foodList;

    //생성자
    public FoodManager() {
        foodList = new ArrayList<FoodItem>();
    }

    //목록 관리
    public void addFood(FoodItem food) {
        foodList.add(food);
    }

    public int getFoodCount() {
        return foodList.size();
    }

    private boolean isValidIndex(int index) {
        return index >= 0 && index < foodList.size();
    }

    public FoodItem getFood(int index) {
        if (!isValidIndex(index)) {
            return null;
        }

        return foodList.get(index);
    }

    public boolean updateFood(int index, FoodItem food) {
        if (!isValidIndex(index)) {
            return false;
        }

        foodList.set(index, food);
        return true;
    }

    public boolean removeFood(int index) {
        if (!isValidIndex(index)) {
            return false;
        }

        foodList.remove(index);
        return true;
    }

    //이름 검색
    public ArrayList<FoodItem> searchFoods(String keyword) {
        ArrayList<FoodItem> result = new ArrayList<FoodItem>();

        for (int i = 0; i < foodList.size(); i++) {
            FoodItem food = foodList.get(i);

            if (food.getName().contains(keyword)) {
                result.add(food);
            }
        }

        return result;
    }

    //수량 차감
    public boolean useFood(int index, int amount) {
        if (!isValidIndex(index) || amount <= 0) {
            return false;
        }

        FoodItem food = foodList.get(index);
        int currentQuantity = food.getQuantity();

        if (amount > currentQuantity) {
            return false;
        }

        food.setQuantity(currentQuantity - amount);
        return true;
    }

    //날짜 검증
    private Calendar createDate(String date) {
        //날짜 형식 검사
        if (date == null || date.length() != 10) {
            return null;
        }

        if (date.charAt(4) != '-' || date.charAt(7) != '-') {
            return null;
        }

        for (int i = 0; i < date.length(); i++) {
            if (i == 4 || i == 7) {
                continue;
            }

            char ch = date.charAt(i);
            if (ch < '0' || ch > '9') {
                return null;
            }
        }

        try {
            int year = Integer.parseInt(date.substring(0, 4));
            int month = Integer.parseInt(date.substring(5, 7));
            int day = Integer.parseInt(date.substring(8, 10));

            if (year < 1 || month < 1 || month > 12) {
                return null;
            }

            //실제 날짜 검사
            Calendar calendar = Calendar.getInstance();
            calendar.clear();

            calendar.setLenient(false);
            calendar.set(year, month - 1, day);

            calendar.getTimeInMillis();
            return calendar;

        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public boolean isValidDate(String date) {
        return createDate(date) != null;
    }

    //소비기한 상태 판정
    public String getExpirationStatus(FoodItem food) {
        if (food.getQuantity() == 0) {
            return "소진";
        }

        Calendar expiration = createDate(food.getExpirationDate());

        if (expiration == null) {
            return "날짜 오류";
        }

        //비교 기준 날짜
        Calendar today = Calendar.getInstance();

        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        Calendar limit = Calendar.getInstance();
        limit.setTimeInMillis(today.getTimeInMillis());
        limit.add(Calendar.DAY_OF_MONTH, 3);

        //기한별 상태 분류
        if (expiration.before(today)) {
            return "기한 경과";
        }

        if (expiration.compareTo(today) == 0) {
            return "오늘까지";
        }

        if (!expiration.after(limit)) {
            return "3일 이내";
        }

        return "여유 있음";
    }

    //소비기한 임박 목록
    public ArrayList<FoodItem> getExpiringFoods() {
        ArrayList<FoodItem> result = new ArrayList<FoodItem>();

        for (int i = 0; i < foodList.size(); i++) {
            FoodItem food = foodList.get(i);
            String status = getExpirationStatus(food);

            if (status.equals("기한 경과") || status.equals("오늘까지") || status.equals("3일 이내")) {
                result.add(food);
            }
        }

        return result;
    }
}
