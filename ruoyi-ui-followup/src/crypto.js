import CryptoJS from 'crypto-js'
import JSEncrypt from 'jsencrypt'

/**
 * 与后端 api-decrypt 对应的接口加解密：
 * 请求：随机 32 位 AES 密钥 → Base64 → 前端公钥 RSA 加密放入请求头；请求体 AES-ECB-PKCS7 加密
 * 响应：请求头密钥用前端私钥 RSA 解密 → Base64 解码得 AES 密钥 → 解密响应体
 * 公私钥与 application.yml 中 api-decrypt 注释的“对应前端”密钥配对，可用环境变量覆盖。
 */
export const ENCRYPT_HEADER = import.meta.env.VITE_APP_ENCRYPT_HEADER || 'encrypt-key'
export const encryptEnabled = import.meta.env.VITE_APP_ENCRYPT === 'true'
const PUBLIC_KEY = import.meta.env.VITE_APP_RSA_PUBLIC_KEY
const PRIVATE_KEY = import.meta.env.VITE_APP_RSA_PRIVATE_KEY

function randomKey() {
  const chars = 'ABCDEFGHJKMNPQRSTWXYZabcdefhijkmnprstwxyz2345678'
  let s = ''
  for (let i = 0; i < 32; i++) s += chars[Math.floor(Math.random() * chars.length)]
  return s
}

const aes = (key) => ({ mode: CryptoJS.mode.ECB, padding: CryptoJS.pad.Pkcs7, key: CryptoJS.enc.Utf8.parse(key) })

/** 加密请求体，返回 { header, body } */
export function encryptRequest(data) {
  const key = randomKey()
  const rsa = new JSEncrypt()
  rsa.setPublicKey(PUBLIC_KEY)
  const header = rsa.encrypt(CryptoJS.enc.Base64.stringify(CryptoJS.enc.Utf8.parse(key)))
  const body = CryptoJS.AES.encrypt(typeof data === 'string' ? data : JSON.stringify(data), aes(key).key, aes(key)).toString()
  return { header, body }
}

/** 解密响应体 */
export function decryptResponse(headerValue, body) {
  const rsa = new JSEncrypt()
  rsa.setPrivateKey(PRIVATE_KEY)
  const base64Key = rsa.decrypt(headerValue)
  const key = CryptoJS.enc.Base64.parse(base64Key).toString(CryptoJS.enc.Utf8)
  const text = CryptoJS.AES.decrypt(body, aes(key).key, aes(key)).toString(CryptoJS.enc.Utf8)
  return JSON.parse(text)
}
