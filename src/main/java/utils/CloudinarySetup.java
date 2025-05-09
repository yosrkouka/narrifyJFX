package Utils;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

public class CloudinarySetup {
    private static final String CLOUD_NAME = "dguqtztwy";
    private static final String API_KEY = "695672352257981";
    private static final String API_SECRET = "IwGsZPunC6lAbWvMd-88-l0Z5-o";

    public static Cloudinary getInstance() {
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", CLOUD_NAME,
                "api_key", API_KEY,
                "api_secret", API_SECRET
        ));
    }
}