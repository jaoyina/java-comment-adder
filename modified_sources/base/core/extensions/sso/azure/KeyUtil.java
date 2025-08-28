package com.deloitte.tms.base.core.extensions.sso.azure;

import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.exception.TmsRuntimeException;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.List;

public class KeyUtil {

    /*** 加载相关数据
 * @param filename 名称
 * @return 返回X509Certificate类型的对象
 */
    public static X509Certificate loadCert(String filename) {
        InputStream in = CoreContextUtil.getResourceAsStream(filename);
        try{
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        X509Certificate validateCert = (X509Certificate) cf.generateCertificate(in);
        return validateCert;
        } catch (Exception e){
            throw new TmsRuntimeException(e);
        }
    }


    /*** 执行readPemPrivateKey操作
 * @param filename 名称
 * @return 返回PrivateKey类型的对象
 */
    public static PrivateKey readPemPrivateKey(String filename) {
        File keyFile = CoreContextUtil.getResourceFile(filename);
        if(keyFile==null){
            throw new TmsRuntimeException("找不到私钥文件"+filename);
        }
        try{
            // 读取文件
            List<String> lines = Files.readAllLines(Paths.get(keyFile.toURI()));
            StringBuffer sb = new StringBuffer();
            for (String line : lines) {
                if ("-----BEGIN PRIVATE KEY-----".equals(line)
                        || "-----END PRIVATE KEY-----".equals(line)
                        || line.isEmpty()) {
                    continue;
                }
                sb.append(line);
            }
//        String key = new String(Files.readAllBytes(Paths.get(filename)), Charset.defaultCharset());
            String privateKeyPEM = sb.toString();
            byte[] encoded = Base64.getDecoder().decode(privateKeyPEM);
            PKCS8EncodedKeySpec pkcs8 = new PKCS8EncodedKeySpec(encoded);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            return kf.generatePrivate(pkcs8);
        } catch (Exception e){
            throw new RuntimeException(e);
        }

    }

}
