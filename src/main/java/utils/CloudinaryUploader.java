package Utils;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import java.io.File;
import java.io.IOException;
import java.util.Map;

public class CloudinaryUploader {
    public static String uploadImage(String filePath) {
        Cloudinary cloudinary = CloudinarySetup.getInstance();
        try {
            File file = new File(filePath);
            Map uploadResult = cloudinary.uploader().upload(file, ObjectUtils.emptyMap());
            return uploadResult.get("secure_url").toString(); // Returns the image URL
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    public static String uploadVideo(String filePath) {
        Cloudinary cloudinary = CloudinarySetup.getInstance();
        try {
            File file = new File(filePath);
            Map uploadResult = cloudinary.uploader().upload(file, ObjectUtils.asMap("resource_type", "video"));
            return uploadResult.get("secure_url").toString(); // Returns the video URL
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
