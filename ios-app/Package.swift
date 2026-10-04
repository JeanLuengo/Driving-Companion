// swift-tools-version: 6.0
import PackageDescription

let package = Package(
    name: "DrivingCompanionCore",
    platforms: [.iOS(.v17), .macOS(.v14)],
    products: [.library(name: "DrivingCompanionCore", targets: ["DrivingCompanionCore"])],
    targets: [
        .target(name: "DrivingCompanionCore"),
        .testTarget(name: "DrivingCompanionCoreTests", dependencies: ["DrivingCompanionCore"])
    ]
)
