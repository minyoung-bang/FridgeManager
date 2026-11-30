package fridge;

import java.io.*;
import java.util.ArrayList;

public class FoodFileManager {
    //저장 파일
    private File file;

    public FoodFileManager(String filePath) {
        file = new File(filePath);
    }

    public String getFilePath() {
        return file.getAbsolutePath();
    }

    //파일 저장
    public void saveFoods(FoodManager manager) throws IOException {
        //저장 데이터 구성 및 검증
        StringBuffer content = new StringBuffer();

        for (int i = 0; i < manager.getFoodCount(); i++) {
            FoodItem food = manager.getFood(i);
            String line = food.getName() + "\t" + food.getCategory() + "\t" + food.getQuantity() + "\t" + food.getUnit() + "\t" + food.getLocation() + "\t" + food.getExpirationDate();

            parseFood(line, i + 1, manager);
            content.append(line).append("\n");
        }

        //저장 경로 준비
        File parent = file.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
            throw new IOException("저장 폴더를 만들 수 없습니다.");
        }

        //파일 출력
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), "UTF-8"));

        try {
            writer.write(content.toString());
        } finally {
            writer.close();
        }
    }

    //파일 불러오기
    public ArrayList<FoodItem> loadFoods(FoodManager manager) throws IOException {
        ArrayList<FoodItem> result = new ArrayList<FoodItem>();

        if (!file.exists()) {
            return result;
        }

        //파일 입력
        BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));

        try {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }

                FoodItem food = parseFood(line, lineNumber, manager);
                result.add(food);
            }
        } finally {
            reader.close();
        }

        return result;
    }

    //파일 데이터 검증
    private FoodItem parseFood(String line, int lineNumber, FoodManager manager) throws IOException {
        //항목 분리 및 형식 검사
        String[] values = line.split("\t", -1);
        String error = lineNumber + "번째 줄: ";

        if (values.length != 6) {
            throw new IOException(error + "항목이 6개가 아닙니다. 탭 구분을 확인해 주세요.");
        }

        if (values[0].trim().length() == 0 || values[0].contains("\n") || values[0].contains("\r")) {
            throw new IOException(error + "식재료 이름이 올바르지 않습니다.");
        }

        //선택 항목 검사
        String[] categories = {"채소", "과일", "육류", "수산물", "유제품", "기타"};
        String[] units = {"개", "팩", "봉지", "병"};
        String[] locations = {"냉장", "냉동", "실온"};

        if (!containsValue(categories, values[1]) || !containsValue(units, values[3]) || !containsValue(locations, values[4])) {
            throw new IOException(error + "분류, 단위 또는 보관 위치가 올바르지 않습니다.");
        }

        //수량 검사
        int quantity;
        try {
            quantity = Integer.parseInt(values[2]);
        } catch (NumberFormatException e) {
            throw new IOException(error + "수량이 정수가 아닙니다.");
        }

        if (quantity < 0) {
            throw new IOException(error + "수량이 음수입니다.");
        }

        //소비기한 검사
        if (!manager.isValidDate(values[5])) {
            throw new IOException(error + "소비기한이 올바른 날짜가 아닙니다.");
        }

        return new FoodItem(values[0], values[1], quantity, values[3], values[4], values[5]);
    }

    private boolean containsValue(String[] values, String target) {
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(target)) {
                return true;
            }
        }
        return false;
    }
}
