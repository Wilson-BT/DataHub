import JSEncrypt from 'jsencrypt';
import { fetchGetPublicKey } from '@/service/api/auth';

/**
 * 判断字符串是否为JSON格式
 */
function isJson(str: any): boolean {
  if (typeof str !== 'string') return false;
  try {
    JSON.parse(str);
    return true;
  } catch {
    return false;
  }
}

/**
 * RSA加密数据
 * 
 * @param data 要加密的数据（字符串或对象）
 * @returns 加密后的字符串
 */
export async function encryptedData(data: string | object): Promise<string> {
  try {
    const response = await fetchGetPublicKey();
    const publicKey = (response as any).publicKey;
    
    if (!publicKey) {
      throw new Error('获取公钥失败');
    }
    
    // 如果是对象，转换为JSON字符串
    let dataStr = typeof data === 'object' ? JSON.stringify(data) : data;
    
    const encrypt = new JSEncrypt();
    encrypt.setPublicKey(`-----BEGIN PUBLIC KEY-----${publicKey}-----END PUBLIC KEY-----`);
    
    const encrypted = encrypt.encrypt(dataStr);
    if (!encrypted) {
      throw new Error('数据加密失败');
    }
    
    return encrypted;
  } catch (error) {
    console.error('RSA加密失败:', error);
    throw error;
  }
}

/**
 * RSA解密数据
 * 
 * @param data 要解密的数据
 * @param privateKey 私钥（可选，如果不提供则使用默认私钥）
 * @returns 解密后的数据
 */
export function decryptedData(data: string, privateKey?: string): any {
  const defaultPrivateKey = 'MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBAMFPa+v52FkSUXvcUnrGI/XzW3EpZRI0s9BCWJ3oNQmEYA5luWW5p8h0uadTIoTyYweFPdH4hveyxlwmS7oefvbIdiP+o+QIYW/R4Wjsb4Yl8MhR4PJqUE3RCy6IT9fM8ckG4kN9ECs6Ja8fQFc6/mSl5dJczzJO3k1rWMBhKJD/AgMBAAECgYEAucMakH9dWeryhrYoRHcXo4giPVJsH9ypVt4KzmOQY/7jV7KFQK3x//27UoHfUCak51sxFw9ek7UmTPM4HjikA9LkYeE7S381b4QRvFuf3L6IbMP3ywJnJ8pPr2l5SqQ00W+oKv+w/VmEsyUHr+k4Z+4ik+FheTkVWp566WbqFsECQQDjYaMcaKw3j2Zecl8T6eUe7fdaRMIzp/gcpPMfT/9rDzIQk+7ORvm1NI9AUmFv/FAlfpuAMrdL2n7p9uznWb7RAkEA2aP934kbXg5bdV0R313MrL+7WTK/qdcYxATUbMsMuWWQBoS5irrt80WCZbG48hpocJavLNjbtrjmUX3CuJBmzwJAOJg8uP10n/+ZQzjEYXh+BszEHDuw+pp8LuT/fnOy5zrJA0dO0RjpXijO3vuiNPVgHXT9z1LQPJkNrb5ACPVVgQJBALPeb4uV0bNrJDUb5RB4ghZnIxv18CcaqNIft7vuGCcFBAIPIRTBprR+RuVq+xHDt3sNXdsvom4h49+Hky1b0ksCQBBwUtVaqH6ztCtwUF1j2c/Zcrt5P/uN7IHAd44K0gIJc1+Csr3qPG+G2yoqRM8KVqLI8Z2ZYn9c+AvEE+L9OQY=';
  
  try {
    const decrypt = new JSEncrypt();
    decrypt.setPrivateKey(`-----BEGIN RSA PRIVATE KEY-----${privateKey || defaultPrivateKey}-----END RSA PRIVATE KEY-----`);
    
    const decrypted = decrypt.decrypt(data);
    if (!decrypted) {
      throw new Error('数据解密失败');
    }
    
    return isJson(decrypted) ? JSON.parse(decrypted) : decrypted;
  } catch (error) {
    console.error('RSA解密失败:', error);
    throw error;
  }
}

/**
 * 密码加密（用于登录时加密密码）
 * 
 * @param password 原始密码
 * @returns 加密后的密码
 */
export async function encryptPassword(password: string): Promise<string> {
  return await encryptedData(password);
} 