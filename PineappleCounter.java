import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.BasicStroke;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class PineappleCounter {

    public static void main(String[] args) {
        String imagePath = (args.length > 0) ? args[0] : "0001.jpg";
        String outputPath = "result.jpg";

        try {
            File file = new File(imagePath);
            if (!file.exists()) {
                System.out.println("Image not found: " + imagePath);
                return;
            }

            BufferedImage img = ImageIO.read(file);
            if (img == null) return;

            double[][] featureMap = preprocess(img);

            int expectedRadius = img.getWidth() / 50; 

            double[][] smoothedMap = smooth2D(featureMap, expectedRadius / 2);

            // Tuning to find exact number
            double thresholdMultiplier = 1.20;
            List<Point> centers = find2DPeaks(smoothedMap, expectedRadius, thresholdMultiplier); 

            int count = centers.size();
            System.out.println("Predicted Pineapple Count: " + count);

            Graphics2D g2d = img.createGraphics();
            g2d.setColor(Color.RED);
            g2d.setStroke(new BasicStroke(3)); 
            
            int markerRadius = Math.max(5, expectedRadius);

            for (Point center : centers) {
                g2d.drawOval(center.x - markerRadius, center.y - markerRadius, markerRadius * 2, markerRadius * 2);
                g2d.fillOval(center.x - 3, center.y - 3, 6, 6); 
            }
            g2d.dispose();

            File outputFile = new File(outputPath);
            ImageIO.write(img, "jpg", outputFile);
            System.out.println("Result image saved to: " + outputFile.getAbsolutePath());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static double[][] preprocess(BufferedImage img) {
        int w = img.getWidth(), h = img.getHeight();
        double[][] diffMap = new double[h][w];
        double[][] grayMap = new double[h][w];

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                double colorVal = Math.max(0, r - b) * 0.8 + Math.max(0, g - b) * 0.2;
                diffMap[y][x] = colorVal;
                
                grayMap[y][x] = (r * 0.3 + g * 0.59 + b * 0.11);
            }
        }

        double[][] finalMap = new double[h][w];
        for (int y = 1; y < h - 1; y++) {
            for (int x = 1; x < w - 1; x++) {
                double gx = (grayMap[y-1][x+1] + 2*grayMap[y][x+1] + grayMap[y+1][x+1])
                          - (grayMap[y-1][x-1] + 2*grayMap[y-1][x-1] + grayMap[y+1][x-1]);
                double gy = (grayMap[y+1][x-1] + 2*grayMap[y+1][x] + grayMap[y+1][x+1])
                          - (grayMap[y-1][x-1] + 2*grayMap[y-1][x] + grayMap[y-1][x+1]);
                
                double edgeVal = Math.sqrt(gx * gx + gy * gy);
                
                finalMap[y][x] = diffMap[y][x] * 0.7 + edgeVal * 0.3;
            }
        }
        return finalMap;
    }

    private static double[][] smooth2D(double[][] map, int radius) {
        int h = map.length;
        int w = map[0].length;
        double[][] temp = new double[h][w];
        double[][] out = new double[h][w];
        
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                double sum = 0;
                int count = 0;
                for(int dx = -radius; dx <= radius; dx++) {
                    int nx = x + dx;
                    if(nx >= 0 && nx < w) {
                        sum += map[y][nx];
                        count++;
                    }
                }
                temp[y][x] = sum / count;
            }
        }
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                double sum = 0;
                int count = 0;
                for(int dy = -radius; dy <= radius; dy++) {
                    int ny = y + dy;
                    if(ny >= 0 && ny < h) {
                        sum += temp[ny][x];
                        count++;
                    }
                }
                out[y][x] = sum / count;
            }
        }
        return out;
    }

    private static List<Point> find2DPeaks(double[][] map, int searchRadius, double thresholdMultiplier) {
        int h = map.length;
        int w = map[0].length;
        
        double avg = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                avg += map[y][x];
            }
        }
        avg /= (h * w);
        
        double threshold = avg * thresholdMultiplier;
        
        List<Point> peaks = new ArrayList<>();
        
        for (int y = searchRadius; y < h - searchRadius; y++) {
            for (int x = searchRadius; x < w - searchRadius; x++) {
                double val = map[y][x];
                if (val < threshold) continue;
                
                boolean isMax = true;
                for (int dy = -searchRadius; dy <= searchRadius && isMax; dy++) {
                    for (int dx = -searchRadius; dx <= searchRadius && isMax; dx++) {
                        if (dx == 0 && dy == 0) continue;
                        if (map[y+dy][x+dx] > val) {
                            isMax = false;
                        }
                    }
                }
                
                if (isMax) {
                    peaks.add(new Point(x, y));
                }
            }
        }
        return peaks;
    }
}