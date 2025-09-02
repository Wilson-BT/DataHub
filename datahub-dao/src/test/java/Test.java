import org.apache.commons.codec.binary.Base64;

import java.nio.charset.StandardCharsets;

public class Test {

    public static void main(String[] args) throws Exception {
        String basicAuthHeader = getBasicAuthHeader("hbn_etl", "Ow3FEXb2BnVhxlsg");
        System.out.println(basicAuthHeader);
    }
    private static String getBasicAuthHeader(String username, String password) {
        String auth = username + ":" + password;
        byte[] encodedAuth = Base64.encodeBase64(auth.getBytes(StandardCharsets.UTF_8));
        return new StringBuilder("Basic ").append(new String(encodedAuth)).toString();
    }

}

// {'Authorization': 'Basic aGJuX2V0bDpPdzNGRVhiMkJuVmh4bHNn', 'Content-Type': 'application/json', 'Expect': '100-continue', 'label': 'python_streamload_09710e4b1b3e467ca06d4176db22197a'}
//                    Basic aGJuX2V0bDpPdzNGRVhiMkJuVmh4bHNn