外部平台部分接口(如微信退款接口)需要ssl双向认证，将客户端证书写入到keystore.jks(pkcs12格式)
keystore本身和内部证书的密码统一为snailreader

keytool import command example:

keytool -importkeystore -srckeystore weixinpay_cert_1292213201.p12 -srcstoretype pkcs12 -destkeystore weixinpay.p12 -deststoretype pkcs12 -destkeypass snailreader -srcalias 'tenpay certificate' -destalias 1292213201