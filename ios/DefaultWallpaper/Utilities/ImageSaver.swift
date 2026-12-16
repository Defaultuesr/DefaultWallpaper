import Foundation
import UIKit
import Photos

/// 原生保存到相册（Photos 框架）
class ImageSaver: NSObject {
    static func save(data: Data, isVideo: Bool, completion: @escaping (Bool) -> Void) {
        PHPhotoLibrary.requestAuthorization { status in
            guard status == .authorized || status == .limited else {
                completion(false); return
            }
            PHPhotoLibrary.shared().performChanges {
                if isVideo {
                    let url = FileManager.default.temporaryDirectory.appendingPathComponent("dw_\(UUID().uuidString).mp4")
                    try? data.write(to: url)
                    PHAssetChangeRequest.creationRequestForAssetFromVideo(atFileURL: url)
                } else {
                    PHAssetChangeRequest.creationRequestForAsset(from: UIImage(data: data)!)
                }
            } completionHandler: { ok, _ in completion(ok) }
        }
    }
}
