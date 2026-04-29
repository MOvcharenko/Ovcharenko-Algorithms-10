package visualization;

import java.awt.*;
import java.util.LinkedList;
import java.util.Queue;
import javax.swing.*;
import separatechaining.SeparateChainingHashST;

public class HashTableVisualizer extends JPanel {
    private SeparateChainingHashST<Integer, String> hashTable;
    private final Queue<AnimationStep> animationQueue = new LinkedList<>();
    private final Timer animationTimer;
    private final int stepDelay = 800;
    
    // Visualization state
    private String currentMessage = "";
    private int highlightedBucket = -1;
    private Integer highlightedKey = null;
    private Integer pendingKey = null;
    private String pendingValue = null;
    
    // Colors
    private final Color BUCKET_COLOR = new Color(200, 220, 240);
    private final Color NODE_COLOR = new Color(173, 216, 230);
    private final Color HIGHLIGHT_COLOR = new Color(255, 255, 150);
    private final Color SEARCH_COLOR = new Color(255, 200, 150);
    
    private static class AnimationStep {
        enum StepType {
            COMPUTE_HASH, CHECK_BUCKET, SEARCH_CHAIN, FOUND, NOT_FOUND,
            INSERT_NODE, UPDATE_NODE, COMPLETE
        }
        
        StepType type;
        Integer key;
        int bucket;
        String message;
        
        AnimationStep(StepType type, Integer key, int bucket, String message) {
            this.type = type;
            this.key = key;
            this.bucket = bucket;
            this.message = message;
        }
    }
    
    public HashTableVisualizer() {
        setBackground(Color.WHITE);
        hashTable = new SeparateChainingHashST<>(10);
        initializeSampleData();
        
        animationTimer = new Timer(stepDelay, e -> processNextAnimationStep());
    }
    
    private void initializeSampleData() {
        hashTable.put(1, "apple");
        hashTable.put(2, "banana");
        hashTable.put(3, "cherry");
        hashTable.put(4, "date");
        hashTable.put(5, "elderberry");
        repaint();
    }
    
    public void animatePut(int key, String val) {
        animationQueue.clear();
        highlightedBucket = -1;
        highlightedKey = null;
        pendingKey = key;
        pendingValue = val;
        
        currentMessage = "Starting put(" + key + ", \"" + val + "\")";
        
        // Generate animation steps
        generatePutAnimationSteps(key, val);
        
        if (!animationTimer.isRunning()) {
            animationTimer.start();
        }
    }
    
    private void generatePutAnimationSteps(int key, String val) {
        int bucket = hash(key);
        
        animationQueue.add(new AnimationStep(
            AnimationStep.StepType.COMPUTE_HASH, key, bucket,
            "Computing hash for " + key + " -> bucket " + bucket
        ));
        
        animationQueue.add(new AnimationStep(
            AnimationStep.StepType.CHECK_BUCKET, key, bucket,
            "Checking bucket " + bucket
        ));
        
        // Check the bucket chain and highlight nodes during insertion.
        boolean duplicateFound = false;
        SeparateChainingHashST.Node<Integer, String> current = hashTable.getTable()[bucket];
        
        while (current != null) {
            animationQueue.add(new AnimationStep(
                AnimationStep.StepType.SEARCH_CHAIN, current.key, bucket,
                "Checking node with key " + current.key
            ));
            
            if (!duplicateFound && current.key.equals(key)) {
                duplicateFound = true;
                animationQueue.add(new AnimationStep(
                    AnimationStep.StepType.FOUND, key, bucket,
                    "Found existing key " + key + ". Inserting duplicate node in bucket."
                ));
            }
            current = current.next;
        }
        
        if (!duplicateFound) {
            animationQueue.add(new AnimationStep(
                AnimationStep.StepType.NOT_FOUND, key, bucket,
                "Key not found in bucket. Inserting new node at bucket " + bucket
            ));
        }
        animationQueue.add(new AnimationStep(
            AnimationStep.StepType.INSERT_NODE, key, bucket,
            "Inserting " + key + " -> \"" + val + "\""
        ));
        
        animationQueue.add(new AnimationStep(
            AnimationStep.StepType.COMPLETE, key, bucket,
            "Operation complete"
        ));
    }
    
    private int hash(int key) {
        return (Integer.hashCode(key) & 0x7fffffff) % hashTable.getTableSize();
    }
    
    private void processNextAnimationStep() {
        if (animationQueue.isEmpty()) {
            animationTimer.stop();
            highlightedBucket = -1;
            highlightedKey = null;
            currentMessage = "";
            pendingKey = null;
            pendingValue = null;
            repaint();
            return;
        }
        
        AnimationStep step = animationQueue.poll();
        currentMessage = step.message;
        highlightedBucket = step.bucket;
        
        switch (step.type) {
            case COMPUTE_HASH, CHECK_BUCKET -> highlightedKey = null;
            case SEARCH_CHAIN, FOUND -> highlightedKey = step.key;
            case NOT_FOUND -> highlightedKey = null;
            case INSERT_NODE, UPDATE_NODE -> {
                if (pendingKey != null && pendingValue != null) {
                    hashTable.put(pendingKey, pendingValue);
                }
                highlightedKey = pendingKey;
            }
            case COMPLETE -> {
                highlightedBucket = -1;
                highlightedKey = null;
            }
        }
        
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw title/message
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.setColor(Color.BLACK);
        if (!currentMessage.isEmpty()) {
            g.drawString(currentMessage, 20, 30);
        }
        
        // Draw hash table
        int startX = 50;
        int startY = 80;
        int bucketHeight = 60;
        int bucketWidth = 150;
        int nodeWidth = 90;
        int nodeHeight = 30;
        int tableSize = hashTable.getTableSize();
        
        SeparateChainingHashST.Node<Integer, String>[] table = hashTable.getTable();
        
        for (int i = 0; i < tableSize; i++) {
            int y = startY + i * bucketHeight;
            
            // Draw bucket index
            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.BOLD, 12));
            g.drawString(String.valueOf(i), startX - 20, y + bucketHeight/2 + 5);
            
            // Draw bucket background
            if (i == highlightedBucket) {
                g.setColor(HIGHLIGHT_COLOR);
            } else {
                g.setColor(BUCKET_COLOR);
            }
            g.fillRect(startX, y, bucketWidth, bucketHeight);
            g.setColor(Color.BLACK);
            g.drawRect(startX, y, bucketWidth, bucketHeight);
            
            // Draw nodes in chain
            int nodeX = startX + bucketWidth + 20;
            SeparateChainingHashST.Node<Integer, String> current = table[i];
            
            while (current != null) {
                // Determine node color
                if (highlightedKey != null && current.key.equals(highlightedKey)) {
                    g.setColor(SEARCH_COLOR);
                } else {
                    g.setColor(NODE_COLOR);
                }
                
                g.fillRect(nodeX, y + (bucketHeight - nodeHeight)/2, nodeWidth, nodeHeight);
                g.setColor(Color.BLACK);
                g.drawRect(nodeX, y + (bucketHeight - nodeHeight)/2, nodeWidth, nodeHeight);
                
                // Draw node content
                String nodeText = current.key + ":" + current.val;
                g.setFont(new Font("Arial", Font.PLAIN, 10));
                FontMetrics fm = g.getFontMetrics();
                int textWidth = fm.stringWidth(nodeText);
                g.drawString(nodeText, nodeX + (nodeWidth - textWidth)/2, 
                           y + bucketHeight/2 + 4);
                
                // Draw arrow to next node
                if (current.next != null) {
                    g.setColor(Color.GRAY);
                    g.drawLine(nodeX + nodeWidth, y + bucketHeight/2, 
                             nodeX + nodeWidth + 15, y + bucketHeight/2);
                    // Draw arrow head
                    int[] xPoints = {nodeX + nodeWidth + 15, nodeX + nodeWidth + 10, nodeX + nodeWidth + 10};
                    int[] yPoints = {y + bucketHeight/2, y + bucketHeight/2 - 5, y + bucketHeight/2 + 5};
                    g.fillPolygon(xPoints, yPoints, 3);
                }
                
                nodeX += nodeWidth + 30;
                current = current.next;
            }
            
            // Draw null indicator if bucket is empty
            if (table[i] == null) {
                g.setColor(Color.GRAY);
                g.setFont(new Font("Arial", Font.ITALIC, 11));
                g.drawString("null", startX + bucketWidth/2 - 15, y + bucketHeight/2 + 5);
            }
        }
        
        // Draw legend
        int legendY = startY + tableSize * bucketHeight + 30;
        g.setFont(new Font("Arial", Font.BOLD, 12));
        g.drawString("Legend:", startX, legendY);
        
        g.setColor(BUCKET_COLOR);
        g.fillRect(startX + 80, legendY - 15, 30, 20);
        g.setColor(Color.BLACK);
        g.drawRect(startX + 80, legendY - 15, 30, 20);
        g.drawString("Bucket", startX + 120, legendY);
        
        g.setColor(HIGHLIGHT_COLOR);
        g.fillRect(startX + 180, legendY - 15, 30, 20);
        g.setColor(Color.BLACK);
        g.drawRect(startX + 180, legendY - 15, 30, 20);
        g.drawString("Current Bucket", startX + 220, legendY);
        
        g.setColor(SEARCH_COLOR);
        g.fillRect(startX + 330, legendY - 15, 30, 20);
        g.setColor(Color.BLACK);
        g.drawRect(startX + 330, legendY - 15, 30, 20);
        g.drawString("Searching/Inserting", startX + 370, legendY);
        
        // Draw stats
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        g.drawString("Size: " + hashTable.size() + " items", startX, legendY + 30);
        g.drawString("Table Size: " + tableSize + " buckets", startX, legendY + 50);
    }
    
    @Override
    public Dimension getPreferredSize() {
        int tableSize = hashTable.getTableSize();
        return new Dimension(900, Math.max(600, 150 + tableSize * 60 + 100));
    }
    
    public static void main(String[] args) {
        JFrame frame = new JFrame("Hash Table Visualization - Separate Chaining");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        HashTableVisualizer visualizer = new HashTableVisualizer();
        JScrollPane scrollPane = new JScrollPane(visualizer);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        frame.add(scrollPane, BorderLayout.CENTER);
        
        JPanel controlPanel = new JPanel();
        JTextField keyField = new JTextField(10);
        JTextField valField = new JTextField(10);
        JButton putButton = new JButton("Put");
        JButton demoButton = new JButton("Demo");
        JButton resetButton = new JButton("Reset");
        
        controlPanel.add(new JLabel("Key:"));
        controlPanel.add(keyField);
        controlPanel.add(new JLabel("Value:"));
        controlPanel.add(valField);
        controlPanel.add(putButton);
        controlPanel.add(demoButton);
        controlPanel.add(resetButton);
        
        frame.add(controlPanel, BorderLayout.SOUTH);
        
        putButton.addActionListener(e -> {
            String keyText = keyField.getText().trim();
            String val = valField.getText().trim();
            if (!keyText.isEmpty() && !val.isEmpty()) {
                try {
                    int key = Integer.parseInt(keyText);
                    visualizer.animatePut(key, val);
                    keyField.setText("");
                    valField.setText("");
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Key must be an integer.", "Invalid Key", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        
        demoButton.addActionListener(e -> {
            visualizer.animatePut(6, "fig");
            
            Timer t1 = new Timer(3000, ev -> visualizer.animatePut(7, "grape"));
            t1.setRepeats(false);
            t1.start();
            
            Timer t2 = new Timer(6000, ev -> visualizer.animatePut(1, "crisp"));
            t2.setRepeats(false);
            t2.start();
            
            Timer t3 = new Timer(9000, ev -> visualizer.animatePut(8, "kiwi"));
            t3.setRepeats(false);
            t3.start();
        });
        
        resetButton.addActionListener(e -> {
            visualizer.animationQueue.clear();
            visualizer.animationTimer.stop();
            visualizer.hashTable = new SeparateChainingHashST<>(10);
            visualizer.initializeSampleData();
            visualizer.highlightedBucket = -1;
            visualizer.highlightedKey = null;
            visualizer.currentMessage = "";
            visualizer.repaint();
        });
        
        frame.setSize(900, 700);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}