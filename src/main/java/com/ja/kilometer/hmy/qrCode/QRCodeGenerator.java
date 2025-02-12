package com.ja.kilometer.hmy.qrCode;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.oned.Code128Writer;

public class QRCodeGenerator {

    private static final SecureRandom random = new SecureRandom();

    // 16자리 숫자로 이루어진 바코드 값 생성
    public static String generateRandomBarcode() {
        long firstPart = (random.nextLong() & Long.MAX_VALUE) % 1_000_000_0000L; // 10자리
        long secondPart = (random.nextLong() & Long.MAX_VALUE) % 1_000_000L; // 6자리
        return String.format("%010d%06d", firstPart, secondPart);
    }

    // 16자리 숫자를 4자리씩 공백을 추가하여 반환
    public static String formatBarcodeWithSpaces(String barcodeData) {
        StringBuilder formattedBarcode = new StringBuilder();
        for (int i = 0; i < barcodeData.length(); i += 4) {
            if (i > 0) {
                formattedBarcode.append(" "); // 4자리마다 공백 추가
            }
            formattedBarcode.append(barcodeData.substring(i, Math.min(i + 4, barcodeData.length())));
        }
        return formattedBarcode.toString();
    }

    // 바코드 생성 및 이미지 저장 후, 이미지 경로 반환
    public static String generateBarcodeImage(String directoryPath, String barcodeData) {
        String formattedBarcode = formatBarcodeWithSpaces(barcodeData); // 공백 추가된 바코드
        String fileName = barcodeData + ".png"; // PNG 확장자로 저장
        int width = 300; // 바코드 가로 크기
        int height = 100; // 바코드 세로 크기
        int fontSize = 18; // 바코드 아래 숫자 크기
        int totalHeight = height + fontSize + 10; // 바코드 + 텍스트 높이

        try {
            // 디렉터리 존재 여부 확인 및 생성
            File directory = new File(directoryPath);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // 바코드 생성
            Map<EncodeHintType, Object> hintMap = new HashMap<>();
            hintMap.put(EncodeHintType.MARGIN, 0); // 여백 제거

            Code128Writer barcodeWriter = new Code128Writer();
            BitMatrix bitMatrix = barcodeWriter.encode(barcodeData, BarcodeFormat.CODE_128, width, height, hintMap);

            // 바코드를 BufferedImage로 변환
            BufferedImage barcodeImage = MatrixToImageWriter.toBufferedImage(bitMatrix);

            // 바코드 아래에 숫자를 추가할 새로운 이미지 생성
            BufferedImage finalImage = new BufferedImage(width, totalHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = finalImage.createGraphics();

            // 배경을 흰색으로 설정
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, width, totalHeight);

            // 바코드 이미지 복사
            g2d.drawImage(barcodeImage, 0, 0, null);

            // 텍스트 추가
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.PLAIN, fontSize));

            // 텍스트를 가로 중앙 정렬
            FontMetrics fm = g2d.getFontMetrics();
            int textWidth = fm.stringWidth(formattedBarcode);
            int x = (width - textWidth) / 2;
            int y = height + fontSize;

            g2d.drawString(formattedBarcode, x, y);

            // 리소스 해제
            g2d.dispose();

            // 파일 저장
            Path path = Path.of(directoryPath, fileName);
            ImageIO.write(finalImage, "PNG", path.toFile());

            System.out.println("바코드 이미지가 생성되었습니다: " + path.toAbsolutePath());

            // 상대 경로로 변경하여 반환 (Spring에서 접근할 수 있도록)
            return "/images/" + fileName;

        } catch (Exception e) {
            System.err.println("오류 발생: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        // 바코드 이미지를 생성하고 경로를 출력
        String barcodeData = generateRandomBarcode(); // 16자리 숫자 바코드
        String directoryPath = "/Users/test/kilometerImage/"; // 경로 설정
        String barcodeImagePath = generateBarcodeImage(directoryPath, barcodeData);
        System.out.println("바코드 이미지 경로: " + barcodeImagePath);
    }
}
