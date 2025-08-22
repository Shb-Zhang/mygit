import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;

// 自定义类用于标记人员是否被移除
class Person {
    int id;
    boolean removed;

    public Person(int id) {
        this.id = id;
        this.removed = false;
    }
}

// 修改 peoplePanel 为自定义面板
class CircularPanel extends JPanel {
    private List<Person> people;
    private static final int CIRCLE_RADIUS = 30; // 每个数字外围小圈的半径，适当增大
    private static final Color ACTIVE_COLOR = new Color(0, 128, 255); // 未移除人员颜色
    private static final Color REMOVED_COLOR = new Color(192, 192, 192); // 已移除人员颜色
    private static final Color SHADOW_COLOR = new Color(0, 0, 0, 30); // 阴影颜色

    public CircularPanel() {
        this.people = new ArrayList<>();
        setBackground(new Color(240, 240, 240)); // 设置面板背景色
    }

    public void setPeople(List<Person> people) {
        this.people = people;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int radius = Math.min(width, height) / 2 - 40;
        int centerX = width / 2;
        int centerY = height / 2;

        int numPeople = people.size();
        Font originalFont = g2d.getFont();
        Font newFont = originalFont.deriveFont(Font.BOLD, 28); // 进一步加大加粗字体
        g2d.setFont(newFont);

        for (int i = 0; i < numPeople; i++) {
            double angle = 2 * Math.PI * i / numPeople;
            int x = (int) (centerX + radius * Math.cos(angle));
            int y = (int) (centerY + radius * Math.sin(angle));

            // 绘制阴影
            g2d.setColor(SHADOW_COLOR);
            Ellipse2D.Double shadow = new Ellipse2D.Double(x - CIRCLE_RADIUS + 3, y - CIRCLE_RADIUS + 3, 2 * CIRCLE_RADIUS, 2 * CIRCLE_RADIUS);
            g2d.fill(shadow);

            // 根据是否移除设置颜色
            g2d.setColor(people.get(i).removed ? REMOVED_COLOR : ACTIVE_COLOR);
            Ellipse2D.Double circle = new Ellipse2D.Double(x - CIRCLE_RADIUS, y - CIRCLE_RADIUS, 2 * CIRCLE_RADIUS, 2 * CIRCLE_RADIUS);
            g2d.fill(circle);

            // 绘制白色边框
            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(3));
            g2d.draw(circle);

            // 绘制数字
            g2d.setColor(Color.WHITE);
            FontMetrics fm = g2d.getFontMetrics();
            int textX = x - fm.stringWidth(String.valueOf(people.get(i).id)) / 2;
            int textY = y + fm.getAscent() / 2;
            g2d.drawString(String.valueOf(people.get(i).id), textX, textY);
        }
        g2d.setFont(originalFont); // 恢复原始字体
    }
}

public class JosephusProblemGUI extends JFrame {
    private static final Color ACTIVE_COLOR = new Color(0, 128, 255); 
    private JTextField nTextField;
    private JTextField mTextField;
    private JButton startButton;
    private JButton nextStepButton;
    private JLabel resultLabel;
    private CircularPanel peoplePanel;
    private List<Person> people;
    private int currentIndex = 0;
    private int m;
    private JLabel outSequenceLabel; // 用于显示出队序列的标签
    private List<Integer> outSequence; // 存储出队序列的列表

    public JosephusProblemGUI() {
        setTitle("约瑟夫环演示");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setBackground(new Color(240, 240, 240)); // 设置窗口背景色

        // 输入面板
        JPanel inputPanel = new JPanel();
        inputPanel.setBackground(new Color(240, 240, 240)); // 设置输入面板背景色
        nTextField = new JTextField(5);
        mTextField = new JTextField(5);
        startButton = new JButton("开始");
        nextStepButton = new JButton("下一步");
        nextStepButton.setEnabled(false);
        resultLabel = new JLabel("请输入总人数和报数间隔");

        // 美化按钮
        startButton.setBackground(ACTIVE_COLOR);
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        nextStepButton.setBackground(ACTIVE_COLOR);
        nextStepButton.setForeground(Color.WHITE);
        nextStepButton.setFocusPainted(false);

        inputPanel.add(new JLabel("总人数 n: "));
        inputPanel.add(nTextField);
        inputPanel.add(new JLabel("报数间隔 m: "));
        inputPanel.add(mTextField);
        inputPanel.add(startButton);
        inputPanel.add(nextStepButton);
        inputPanel.add(resultLabel);

        // 人员面板初始化
        peoplePanel = new CircularPanel();

        // 初始化出队序列标签和列表
        outSequenceLabel = new JLabel("出队序列: ");
        // 设置支持中文的字体，这里使用宋体，字号 20 加粗，可根据需求调整
        Font outSequenceFont = new Font("宋体", Font.BOLD, 40); 
        outSequenceLabel.setFont(outSequenceFont);
        // 设置标签文字颜色
        outSequenceLabel.setForeground(Color.BLUE); 
        outSequenceLabel.setBackground(new Color(240, 240, 240));
        outSequenceLabel.setOpaque(true);
        outSequence = new ArrayList<>();

        add(inputPanel, BorderLayout.NORTH);
        add(peoplePanel, BorderLayout.CENTER);
        add(outSequenceLabel, BorderLayout.SOUTH); // 将出队序列标签添加到界面底部

        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int n = Integer.parseInt(nTextField.getText());
                    m = Integer.parseInt(mTextField.getText());
                    initializePeople(n);
                    nextStepButton.setEnabled(true);
                    resultLabel.setText("开始演示，点击下一步");
                    outSequence.clear(); // 开始新演示时清空出队序列
                    outSequenceLabel.setText("出队序列: ");
                } catch (NumberFormatException ex) {
                    resultLabel.setText("请输入有效的整数");
                }
            }
        });

        nextStepButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int activeCount = 0;
                for (Person person : people) {
                    if (!person.removed) {
                        activeCount++;
                    }
                }
                if (activeCount > 0) {
                    int count = 0;
                    while (true) {
                        if (!people.get(currentIndex).removed) {
                            count++;
                            if (count == m) {
                                break;
                            }
                        }
                        currentIndex = (currentIndex + 1) % people.size();
                    }
                    people.get(currentIndex).removed = true;
                    int outId = people.get(currentIndex).id;
                    outSequence.add(outId); // 将出队的编号添加到序列中
                    updatePeoplePanel();
                    activeCount--;
                    if (activeCount == 0) {
                        resultLabel.setText("演示结束");
                        nextStepButton.setEnabled(false);
                    } else {
                        resultLabel.setText("编号 " + outId + " 出列，剩余 " + activeCount + " 人");
                    }
                    // 更新出队序列标签
                    StringBuilder sb = new StringBuilder("出队序列: ");
                    for (int id : outSequence) {
                        sb.append(id).append(" ");
                    }
                    outSequenceLabel.setText(sb.toString());
                    currentIndex = (currentIndex + 1) % people.size();
                }
            }
        });
    }

    private void initializePeople(int n) {
        people = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            people.add(new Person(i));
        }
        peoplePanel.setPeople(people);
        currentIndex = 0;
    }

    private void updatePeoplePanel() {
        peoplePanel.setPeople(people);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                JosephusProblemGUI gui = new JosephusProblemGUI();
                gui.setVisible(true);
            }
        });
    }
}