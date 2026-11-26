import Foundation
import CoreGraphics
import ImageIO
import Vision

// Fast native macOS OCR engine using Apple Vision Framework
let args = CommandLine.arguments
guard args.count >= 2 else {
    fputs("Usage: ocr_extractor <image_path>\n", stderr)
    exit(1)
}

let imagePath = args[1]
let url = URL(fileURLWithPath: imagePath)

guard let imageSource = CGImageSourceCreateWithURL(url as CFURL, nil),
      let cgImage = CGImageSourceCreateImageAtIndex(imageSource, 0, nil) else {
    fputs("Error: Failed to load image at \(imagePath)\n", stderr)
    exit(1)
}

let request = VNRecognizeTextRequest()
request.recognitionLevel = .accurate
request.usesLanguageCorrection = false

let handler = VNImageRequestHandler(cgImage: cgImage, options: [:])
do {
    try handler.perform([request])
} catch {
    fputs("Error: OCR processing failed: \(error.localizedDescription)\n", stderr)
    exit(1)
}

if let results = request.results {
    for observation in results {
        if let candidate = observation.topCandidates(1).first {
            print(candidate.string)
        }
    }
}
fflush(stdout)
exit(0)
