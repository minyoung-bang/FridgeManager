package fridge;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Color;
import java.awt.Component;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Vector;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.util.ArrayList;
import java.io.IOException;

public class FoodFrame extends JFrame {
    //목록 컴포넌트
    private JList<FoodItem> foodList = new JList<FoodItem>();

    //데이터 관리
    private FoodManager manager = new FoodManager();

    private FoodFileManager fileManager = new FoodFileManager("data/foods.txt");

    //기능 버튼
    private JButton saveButton = new JButton("저장");
    private JButton addButton = new JButton("등록");
    private JButton updateButton = new JButton("수정");
    private JButton deleteButton = new JButton("삭제");
    private JButton searchButton = new JButton("검색");
    private JButton showAllButton = new JButton("전체 보기");
    private JButton clearButton = new JButton("입력 초기화");

    //상태 안내
    private JLabel statusLabel = new JLabel("식재료 정보를 입력해 주세요.");

    //입력 컴포넌트
    private JTextField nameField = new JTextField();
    private JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 0, Integer.MAX_VALUE, 1));
    private JTextField dateField = new JTextField();
    private JTextField searchField = new JTextField(15);

    //선택 항목
    private String[] categories = {"채소", "과일", "육류", "수산물", "유제품", "기타"};
    private String[] units = {"개", "팩", "봉지", "병"};
    private String[] locations = {"냉장", "냉동", "실온"};

    //선택 컴포넌트
    private JComboBox<String> categoryBox = new JComboBox<String>(categories);
    private JComboBox<String> unitBox = new JComboBox<String>(units);
    private JComboBox<String> locationBox = new JComboBox<String>(locations);

    //화면 초기화
    public FoodFrame() {
        super("냉장고 식재료 관리");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setSize(1000, 600);
        setLayout(new BorderLayout(10, 10));

        //화면 배치
        add(createSearchPanel(), BorderLayout.NORTH);
        add(new JScrollPane(foodList), BorderLayout.CENTER);
        add(createInputPanel(), BorderLayout.EAST);
        add(createButtonPanel(), BorderLayout.SOUTH);

        //버튼 이벤트 연결
        addButton.addActionListener(new AddFoodListener());
        updateButton.addActionListener(new UpdateFoodListener());
        deleteButton.addActionListener(new DeleteFoodListener());

        //목록 표시 및 선택 설정
        foodList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        foodList.setCellRenderer(new FoodCellRenderer());
        foodList.addListSelectionListener(new FoodSelectionListener());

        //검색 및 기타 버튼 이벤트 연결
        SearchFoodListener searchListener = new SearchFoodListener();
        searchButton.addActionListener(searchListener);
        searchField.addActionListener(searchListener);
        showAllButton.addActionListener(new ShowAllFoodListener());
        clearButton.addActionListener(new ClearInputListener());
        saveButton.addActionListener(new SaveFoodListener());

        //수량 입력 설정
        JSpinner.NumberEditor quantityEditor = new JSpinner.NumberEditor(quantitySpinner, "0");
        quantitySpinner.setEditor(quantityEditor);
        quantityEditor.getTextField().setEditable(true);
        quantityEditor.getTextField().setFocusLostBehavior(JFormattedTextField.PERSIST);

        //저장 데이터 복원
        loadSavedFoods();

        setVisible(true);
    }

    //검색 영역
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        panel.add(new JLabel("식재료 이름:"));
        panel.add(searchField);

        panel.add(searchButton);
        panel.add(showAllButton);

        return panel;
    }

    //입력 영역
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 5, 10));

        formPanel.add(new JLabel("식재료 이름"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("분류"));
        formPanel.add(categoryBox);

        formPanel.add(new JLabel("현재 재고 수량"));
        formPanel.add(quantitySpinner);

        formPanel.add(new JLabel("단위"));
        formPanel.add(unitBox);

        formPanel.add(new JLabel("보관 위치"));
        formPanel.add(locationBox);

        formPanel.add(new JLabel("소비기한"));
        formPanel.add(dateField);

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(new JLabel("날짜 입력 예: 2026-12-05"), BorderLayout.SOUTH);

        return panel;
    }

    //버튼 및 상태 영역
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel buttonPanel = new JPanel(new FlowLayout());

        buttonPanel.add(addButton);

        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);

        buttonPanel.add(saveButton);
        buttonPanel.add(clearButton);

        panel.add(buttonPanel, BorderLayout.CENTER);
        panel.add(statusLabel, BorderLayout.SOUTH);

        return panel;
    }

    //목록 갱신
    private void refreshFoodList() {
        ArrayList<FoodItem> items = new ArrayList<FoodItem>();

        for (int i = 0; i < manager.getFoodCount(); i++) {
            items.add(manager.getFood(i));
        }

        searchField.setText("");

        displayFoods(items);
    }

    private void displayFoods(ArrayList<FoodItem> items) {
        Vector<FoodItem> displayItems = new Vector<FoodItem>();

        for (int i = 0; i < items.size(); i++) {
            displayItems.add(items.get(i));
        }

        foodList.setListData(displayItems);
    }

    private boolean isValidDate(String date) {
        return manager.isValidDate(date);
    }

    //등록 이벤트
    private class AddFoodListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            FoodItem food = readFoodFromInput(false);

            if (food == null) {
                return;
            }

            manager.addFood(food);
            refreshFoodList();

            clearInputFields();
            statusLabel.setText(food.getName() + " 등록 완료 / 총 " + manager.getFoodCount() + "개 항목");
        }
    }

    //목록 선택 이벤트
    private class FoodSelectionListener implements ListSelectionListener {
        @Override
        public void valueChanged(ListSelectionEvent e) {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int index = foodList.getSelectedIndex();

            if (index == -1) {
                return;
            }

            FoodItem food = foodList.getSelectedValue();

            nameField.setText(food.getName());
            quantitySpinner.setValue(food.getQuantity());

            dateField.setText(food.getExpirationDate());
            categoryBox.setSelectedItem(food.getCategory());

            unitBox.setSelectedItem(food.getUnit());
            locationBox.setSelectedItem(food.getLocation());

            String expirationStatus = manager.getExpirationStatus(food);

            statusLabel.setText(food.getName() + " 선택됨 / 상태: " + expirationStatus);
        }
    }

    //수정 이벤트
    private class UpdateFoodListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int index = getSelectedFoodIndex();

            if (index == -1) {
                statusLabel.setText("수정할 식재료를 목록에서 선택해 주세요.");
                return;
            }

            FoodItem food = readFoodFromInput(true);

            if (food == null) {
                return;
            }

            boolean success = manager.updateFood(index, food);

            if (!success) {
                statusLabel.setText("수정할 식재료를 찾을 수 없습니다.");
                return;
            }

            refreshFoodList();
            clearInputFields();

            statusLabel.setText(food.getName() + " 수정 완료");
        }
    }

    //삭제 이벤트
    private class DeleteFoodListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int index = getSelectedFoodIndex();

            if (index == -1) {
                statusLabel.setText("삭제할 식재료를 목록에서 선택해 주세요.");
                return;
            }

            String name = foodList.getSelectedValue().getName();

            boolean success = manager.removeFood(index);

            if (!success) {
                statusLabel.setText("삭제할 식재료를 찾을 수 없습니다.");
                return;
            }

            refreshFoodList();
            clearInputFields();

            statusLabel.setText(name + " 삭제 완료 / 총 " + manager.getFoodCount() + "개 항목");
        }
    }

    //공통 입력 처리
    private FoodItem readFoodFromInput(boolean allowZero) {
        //입력값 수집
        String name = nameField.getText().trim();
        String expirationDate = dateField.getText().trim();

        JSpinner.NumberEditor editor = (JSpinner.NumberEditor) quantitySpinner.getEditor();

        String quantityText = editor.getTextField().getText().trim();

        //수량 형식 검사
        int quantity;

        try {
            quantity = Integer.parseInt(quantityText);
        } catch (NumberFormatException exception) {
            statusLabel.setText("수량은 0 이상의 정수로 입력해 주세요.");
            return null;
        }

        //입력 조건 검사
        if (name.length() == 0) {
            statusLabel.setText("식재료 이름을 입력해 주세요.");
            return null;
        }

        if (quantity < 0) {
            statusLabel.setText("수량은 0 이상이어야 합니다.");
            return null;
        }

        if (!allowZero && quantity == 0) {
            statusLabel.setText("새 식재료의 등록 수량은 1 이상이어야 합니다.");
            return null;
        }

        if (!isValidDate(expirationDate)) {
            statusLabel.setText("소비기한을 올바른 날짜로 입력해 주세요. 예: 2026-12-05");
            return null;
        }

        //식재료 객체 구성
        String category = (String) categoryBox.getSelectedItem();
        String unit = (String) unitBox.getSelectedItem();

        String location = (String) locationBox.getSelectedItem();

        quantitySpinner.setValue(quantity);

        return new FoodItem(name, category, quantity, unit, location, expirationDate);
    }

    //입력 상태 초기화
    private void clearInputFields() {
        foodList.clearSelection();

        nameField.setText("");
        dateField.setText("");

        quantitySpinner.setValue(1);

        categoryBox.setSelectedIndex(0);
        unitBox.setSelectedIndex(0);
        locationBox.setSelectedIndex(0);
    }

    //선택 항목과 원본 목록 연결
    private int getSelectedFoodIndex() {
        FoodItem selectedFood = foodList.getSelectedValue();

        if (selectedFood == null) {
            return -1;
        }

        for (int i = 0; i < manager.getFoodCount(); i++) {
            if (manager.getFood(i) == selectedFood) {
                return i;
            }
        }

        return -1;
    }

    //검색 이벤트
    private class SearchFoodListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String keyword = searchField.getText().trim();

            if (keyword.length() == 0) {
                refreshFoodList();
                clearInputFields();

                statusLabel.setText("전체 " + manager.getFoodCount() + "개 항목을 표시합니다.");
                return;
            }

            ArrayList<FoodItem> result = manager.searchFoods(keyword);

            displayFoods(result);
            clearInputFields();

            statusLabel.setText("'" + keyword + "' 검색 결과: " + result.size() + "개 항목");
        }
    }

    //전체 보기 이벤트
    private class ShowAllFoodListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            refreshFoodList();
            clearInputFields();

            statusLabel.setText("전체 " + manager.getFoodCount() + "개 항목을 표시합니다.");
        }
    }

    //초기화 이벤트
    private class ClearInputListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            clearInputFields();

            statusLabel.setText("입력란을 초기화했습니다.");
        }
    }

    //목록 항목 표시
    private class FoodCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

            FoodItem food = (FoodItem) value;
            String status = manager.getExpirationStatus(food);

            //소비기한별 배경색
            Color background = new Color(230, 230, 230);

            if (status.equals("기한 경과")) {
                background = new Color(255, 205, 205);
            }
            else if (status.equals("오늘까지") || status.equals("3일 이내")) {
                background = new Color(255, 240, 170);
            }
            else if (status.equals("여유 있음")) {
                background = new Color(205, 240, 205);
            }

            setText("[" + status + "] " + food.toString());

            setOpaque(true);
            setForeground(Color.BLACK);
            setBackground(background);

            //선택 항목 테두리
            if (isSelected) {
                setBorder(BorderFactory.createLineBorder(new Color(40, 70, 130), 2));
                setText("▶ " + getText());
            } else {
                setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
            }

            return this;
        }
    }

    //시작 시 파일 복원
    private void loadSavedFoods() {
        try {
            ArrayList<FoodItem> loadedFoods = fileManager.loadFoods(manager);

            for (int i = 0; i < loadedFoods.size(); i++) {
                manager.addFood(loadedFoods.get(i));
            }

            refreshFoodList();
            statusLabel.setText("현재 식재료: " + manager.getFoodCount() + "개 항목 / 변경 후 저장 버튼을 눌러 주세요.");

        } catch (IOException e) {
            //불러오기 실패 처리
            saveButton.setEnabled(false);
            statusLabel.setText("불러오기 실패: " + e.getMessage());

            System.err.println("불러오기 실패 파일: " + fileManager.getFilePath());
        }
    }

    //저장 이벤트
    private class SaveFoodListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                fileManager.saveFoods(manager);
                statusLabel.setText("저장 완료: " + manager.getFoodCount() + "개 항목");

                System.out.println("저장 위치: " + fileManager.getFilePath());

            } catch (IOException exception) {
                statusLabel.setText("저장 실패: " + exception.getMessage());
            }
        }
    }

    //실행 진입점
    public static void main(String[] args) {
        new FoodFrame();
    }
}
