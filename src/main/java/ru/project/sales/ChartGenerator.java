package ru.project.sales;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Map;
import javax.imageio.ImageIO;

/** Рисует простые столбчатые диаграммы средствами Java (без дополнительной библиотеки). */
public class ChartGenerator {
    public void saveBarChart(Map<String,Double> data, String title, String fileName) throws Exception {
        int width=1100, height=650, left=90, bottom=150, top=80, right=40;
        BufferedImage image=new BufferedImage(width,height,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();
        g.setColor(Color.WHITE); g.fillRect(0,0,width,height);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(35,35,45)); g.setFont(new Font("SansSerif",Font.BOLD,25));
        g.drawString(title, left, 42);
        int plotW=width-left-right, plotH=height-top-bottom;
        g.setColor(Color.LIGHT_GRAY); g.drawLine(left,top,left,top+plotH); g.drawLine(left,top+plotH,left+plotW,top+plotH);
        double max=data.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);
        int n=Math.max(data.size(),1), slot=plotW/n, barW=Math.max(12,(int)(slot*0.62));
        int i=0;
        for(var e:data.entrySet()) {
            int bh=(int)(e.getValue()/max*(plotH-25));
            int x=left+i*slot+(slot-barW)/2, y=top+plotH-bh;
            g.setColor(new Color(83,105,170)); g.fillRoundRect(x,y,barW,bh,8,8);
            g.setColor(Color.DARK_GRAY); g.setFont(new Font("SansSerif",Font.PLAIN,13));
            drawLabel(g, e.getKey(), left+i*slot+slot/2, top+plotH+25, slot-8);
            String value=String.format("%.0f",e.getValue());
            g.drawString(value,x-5,Math.max(top+15,y-8));
            i++;
        }
        g.dispose();
        File file=new File(fileName); file.getParentFile().mkdirs(); ImageIO.write(image,"png",file);
    }

    /** Подписывает столбец по центру, перенося длинное название на новые строки. */
    private void drawLabel(Graphics2D g, String text, int centerX, int y, int maxWidth) {
        FontMetrics fm = g.getFontMetrics();
        String line = "";
        for (String word : text.split(" ")) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && fm.stringWidth(candidate) > maxWidth) {
                g.drawString(line, centerX - fm.stringWidth(line)/2, y);
                y += fm.getHeight();
                line = word;
            } else {
                line = candidate;
            }
        }
        g.drawString(line, centerX - fm.stringWidth(line)/2, y);
    }
}