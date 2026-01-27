package com.insight.util.ocr;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;

/**
 * OCR 工具类，用于文字识别
 * 使用 Tess4J + OpenCV 库实现 OCR 功能
 */
public class OCRUtil {

    // 静态实例，用于复用
    private static final ITesseract tesseract;

    // 页面分割模式常量
    public static final int PSM_AUTO = 3;
    public static final int PSM_SINGLE_BLOCK = 1;
    public static final int PSM_SINGLE_LINE = 7;
    public static final int PSM_SINGLE_WORD = 8;
    public static final int PSM_SINGLE_CHAR = 10;

    // OCR 引擎模式常量
    public static final int OEM_DEFAULT = 3;
    public static final int OEM_LSTM_ONLY = 1;
    public static final int OEM_TESSERACT_ONLY = 0;
    public static final int OEM_TESSERACT_LSTM_COMBINED = 2;

    // 标记 OpenCV 是否加载成功
    private static boolean opencvLoaded = false;

    // 静态初始化块，配置 Tesseract 和 OpenCV
    static {
        // 尝试加载 OpenCV 库
        try {
            System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
            opencvLoaded = true;
            System.out.println("OpenCV 库加载成功");
        } catch (UnsatisfiedLinkError e) {
            opencvLoaded = false;
            System.err.println("OpenCV 库加载失败: " + e.getMessage());
            System.err.println("将使用基本的 OCR 功能，不进行图像预处理");
        }
        
        // 初始化 Tesseract
        tesseract = new Tesseract();
        // 设置语言为英文和中文
        tesseract.setLanguage("eng+chi_sim");
        // 设置页面分割模式
        tesseract.setPageSegMode(PSM_AUTO);
        // 设置 OCR 引擎模式
        tesseract.setOcrEngineMode(OEM_DEFAULT);
        // 设置数据路径（如果需要自定义 tessdata 目录）
        // tesseract.setDatapath("path/to/tessdata");
    }

    public static void main(String[] args) {
        
        try {
            // 使用用户指定的图片路径进行测试
            String imagePath = "/Users/zhengwei/Downloads/20260123122725_3_14.jpg";
            System.out.println("正在识别图片: " + imagePath);
            String text = recognizeText(new File(imagePath));
            System.out.println("识别到的文本: " + text);
        } catch (TesseractException e) {
            System.err.println("OCR 识别错误: " + e.getMessage());
        }
    }

    /**
     * 使用 OpenCV 预处理图像，提高 OCR 识别准确率
     * @param image BufferedImage 对象
     * @return 预处理后的 BufferedImage 对象
     */
    private static BufferedImage preprocessImage(BufferedImage image) {
        // 如果 OpenCV 没有加载成功，直接返回原始图像
        if (!opencvLoaded) {
            return image;
        }
        
        try {
            // 将 BufferedImage 转换为 Mat
            Mat mat = bufferedImageToMat(image);
            
            // 转换为灰度图像
            Mat grayMat = new Mat();
            Imgproc.cvtColor(mat, grayMat, Imgproc.COLOR_BGR2GRAY);
            
            // 高斯模糊降噪
            Mat blurMat = new Mat();
            Imgproc.GaussianBlur(grayMat, blurMat, new Size(3, 3), 0);
            
            // 二值化处理
            Mat binaryMat = new Mat();
            Imgproc.adaptiveThreshold(blurMat, binaryMat, 255, Imgproc.ADAPTIVE_THRESH_GAUSSIAN_C, Imgproc.THRESH_BINARY, 11, 2);
            
            // 将 Mat 转换回 BufferedImage
            return matToBufferedImage(binaryMat);
        } catch (Exception e) {
            // 如果预处理失败，返回原始图像
            System.err.println("图像预处理失败: " + e.getMessage());
            return image;
        }
    }

    /**
     * 将 BufferedImage 转换为 OpenCV 的 Mat 对象
     * @param image BufferedImage 对象
     * @return Mat 对象
     */
    private static Mat bufferedImageToMat(BufferedImage image) {
        try {
            // 将 BufferedImage 转换为字节数组
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "jpg", baos);
            byte[] bytes = baos.toByteArray();
            
            // 将字节数组转换为 Mat
            Mat mat = Imgcodecs.imdecode(new MatOfByte(bytes), Imgcodecs.IMREAD_COLOR);
            return mat;
        } catch (Exception e) {
            throw new RuntimeException("无法将 BufferedImage 转换为 Mat", e);
        }
    }

    /**
     * 将 OpenCV 的 Mat 对象转换为 BufferedImage
     * @param mat Mat 对象
     * @return BufferedImage 对象
     */
    private static BufferedImage matToBufferedImage(Mat mat) {
        try {
            // 将 Mat 转换为字节数组
            MatOfByte mob = new MatOfByte();
            Imgcodecs.imencode(".jpg", mat, mob);
            byte[] bytes = mob.toArray();
            
            // 将字节数组转换为 BufferedImage
            ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
            return ImageIO.read(bais);
        } catch (Exception e) {
            throw new RuntimeException("无法将 Mat 转换为 BufferedImage", e);
        }
    }

    /**
     * 从图片文件中识别文本
     * @param imageFile 图片文件
     * @return 识别出的文本
     * @throws TesseractException OCR 识别异常
     */
    public static String recognizeText(File imageFile) throws TesseractException {
        try {
            // 读取图片文件为 BufferedImage
            BufferedImage image = ImageIO.read(imageFile);
            if (image == null) {
                throw new TesseractException("无法从文件中读取图像");
            }
            // 预处理图像
            BufferedImage processedImage = preprocessImage(image);
            // 识别文本
            return tesseract.doOCR(processedImage);
        } catch (Exception e) {
            if (e instanceof TesseractException) {
                throw (TesseractException) e;
            }
            throw new TesseractException(e.getMessage(), e);
        }
    }

    /**
     * 从输入流中识别文本
     * @param inputStream 输入流
     * @return 识别出的文本
     * @throws TesseractException OCR 识别异常
     */
    public static String recognizeText(InputStream inputStream) throws TesseractException {
        try {
            BufferedImage image = ImageIO.read(inputStream);
            if (image == null) {
                throw new TesseractException("无法从输入流中读取图像");
            }
            // 预处理图像
            BufferedImage processedImage = preprocessImage(image);
            // 识别文本
            return tesseract.doOCR(processedImage);
        } catch (Exception e) {
            if (e instanceof TesseractException) {
                throw (TesseractException) e;
            }
            throw new TesseractException(e.getMessage(), e);
        }
    }

    /**
     * 从 BufferedImage 对象中识别文本
     * @param image BufferedImage 对象
     * @return 识别出的文本
     * @throws TesseractException OCR 识别异常
     */
    public static String recognizeText(BufferedImage image) throws TesseractException {
        // 预处理图像
        BufferedImage processedImage = preprocessImage(image);
        // 识别文本
        return tesseract.doOCR(processedImage);
    }

    /**
     * 从指定区域识别文本
     * @param imageFile 图片文件
     * @param x 区域左上角 x 坐标
     * @param y 区域左上角 y 坐标
     * @param width 区域宽度
     * @param height 区域高度
     * @return 识别出的文本
     * @throws TesseractException OCR 识别异常
     */
    public static String recognizeText(File imageFile, int x, int y, int width, int height) throws TesseractException {
        try {
            // 读取图片文件为 BufferedImage
            BufferedImage image = ImageIO.read(imageFile);
            if (image == null) {
                throw new TesseractException("无法从文件中读取图像");
            }
            // 裁剪图像到指定区域
            BufferedImage subImage = image.getSubimage(x, y, width, height);
            // 预处理图像
            BufferedImage processedImage = preprocessImage(subImage);
            // 识别文本
            return tesseract.doOCR(processedImage);
        } catch (Exception e) {
            if (e instanceof TesseractException) {
                throw (TesseractException) e;
            }
            throw new TesseractException(e.getMessage(), e);
        }
    }

    /**
     * 从指定区域识别文本
     * @param image BufferedImage 对象
     * @param x 区域左上角 x 坐标
     * @param y 区域左上角 y 坐标
     * @param width 区域宽度
     * @param height 区域高度
     * @return 识别出的文本
     * @throws TesseractException OCR 识别异常
     */
    public static String recognizeText(BufferedImage image, int x, int y, int width, int height) throws TesseractException {
        try {
            // 裁剪图像到指定区域
            BufferedImage subImage = image.getSubimage(x, y, width, height);
            // 预处理图像
            BufferedImage processedImage = preprocessImage(subImage);
            // 识别文本
            return tesseract.doOCR(processedImage);
        } catch (Exception e) {
            if (e instanceof TesseractException) {
                throw (TesseractException) e;
            }
            throw new TesseractException(e.getMessage(), e);
        }
    }

    /**
     * 设置识别语言
     * @param language 语言代码，例如 "eng" 表示英文，"chi_sim" 表示简体中文
     */
    public static void setLanguage(String language) {
        tesseract.setLanguage(language);
    }

    /**
     * 设置页面分割模式
     * @param mode 页面分割模式，使用类中定义的常量
     */
    public static void setPageSegMode(int mode) {
        tesseract.setPageSegMode(mode);
    }

    /**
     * 设置 OCR 引擎模式
     * @param mode OCR 引擎模式，使用类中定义的常量
     */
    public static void setOcrEngineMode(int mode) {
        tesseract.setOcrEngineMode(mode);
    }

    /**
     * 设置 tessdata 目录路径
     * @param datapath tessdata 目录路径
     */
    public static void setDatapath(String datapath) {
        tesseract.setDatapath(datapath);
    }
}
