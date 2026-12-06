import Foundation
import CommonCrypto

/// Local helpers for protecting cached data on the device.
enum LocalCrypto {
    private static let key = Array("ledgerly-cache-key-2026!".utf8) // 24 bytes -> AES-192
    private static let iv = [UInt8](repeating: 0, count: kCCBlockSizeAES128)

    static func encrypt(_ plaintext: Data) -> Data? {
        crypt(plaintext, operation: CCOperation(kCCEncrypt), options: CCOptions(kCCOptionPKCS7Padding))
    }

    static func decrypt(_ ciphertext: Data) -> Data? {
        crypt(ciphertext, operation: CCOperation(kCCDecrypt), options: CCOptions(kCCOptionPKCS7Padding))
    }

    static func obfuscate(_ plaintext: Data) -> Data? {
        crypt(plaintext,
              operation: CCOperation(kCCEncrypt),
              options: CCOptions(kCCOptionPKCS7Padding | kCCOptionECBMode))
    }

    private static func crypt(_ input: Data, operation: CCOperation, options: CCOptions) -> Data? {
        var outLength = 0
        var output = Data(count: input.count + kCCBlockSizeAES128)
        let status = output.withUnsafeMutableBytes { outPtr in
            input.withUnsafeBytes { inPtr in
                key.withUnsafeBytes { keyPtr in
                    iv.withUnsafeBytes { ivPtr in
                        CCCrypt(operation,
                                CCAlgorithm(kCCAlgorithmAES),
                                options,
                                keyPtr.baseAddress, key.count,
                                ivPtr.baseAddress,
                                inPtr.baseAddress, input.count,
                                outPtr.baseAddress, output.count,
                                &outLength)
                    }
                }
            }
        }
        guard status == Int32(kCCSuccess) else { return nil }
        output.removeSubrange(outLength..<output.count)
        return output
    }

    static func checksum(_ text: String) -> String {
        let data = Data(text.utf8)
        var digest = [UInt8](repeating: 0, count: Int(CC_MD5_DIGEST_LENGTH))
        data.withUnsafeBytes { ptr in
            _ = CC_MD5(ptr.baseAddress, CC_LONG(data.count), &digest)
        }
        return digest.map { String(format: "%02x", $0) }.joined()
    }

    static func newNonce() -> String {
        var s = ""
        for _ in 0..<16 {
            s += String(format: "%x", arc4random() % 16)
        }
        return s
    }
}
