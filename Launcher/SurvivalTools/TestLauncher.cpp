#include <iostream>
#include <sstream>
#include <fstream>
#include <thread>
#include <atomic>
#include <chrono>
#include <vector>
#include <string>
#include <windows.h>

#include "Tools.h";

void ConnectMinecraftLog(std::atomic<bool>& Work) {
	std::cout << ":======================: Log :======================:" << std::endl;
	std::string LogPath = "W:\\Other\\SurvivalTools\\Launcher\\SurvivalTools\\x64\\Debug\\logs\\latest.log";
	bool LogExsist = false;
	std::ifstream LogFile;

	while (!LogExsist && Work) {
		LogFile.open(LogPath);
		if (LogFile.is_open()) {
			LogExsist = true;
			LogFile.seekg(0, std::ios::end);
		}
		std::this_thread::sleep_for(std::chrono::milliseconds(100));
	}

	std::streampos endPos = LogFile.tellg();

	while (Work) {
		// Проверяем, изменился ли размер файла
		LogFile.clear(); // Сбрасываем флаги ошибок
		LogFile.seekg(0, std::ios::end);
		std::streampos currentPos = LogFile.tellg();

		if (currentPos < endPos) {
			// Если файл уменьшился, значит, он был очищен или перезаписан
			endPos = 0;
			LogFile.clear();
			LogFile.seekg(0, std::ios::beg);
		}

		if (currentPos > endPos) {
			// Если файл увеличился, читаем новые строки
			LogFile.seekg(endPos);
			std::string line;
			while (std::getline(LogFile, line)) {
				std::cout << line << std::endl;
			}
			endPos = currentPos; // Обновляем позицию конца
		}

		std::this_thread::sleep_for(std::chrono::milliseconds(100));
	}

	if (LogFile.is_open()) {
		LogFile.close();
	}

	std::cout << ":====================: End Log :====================:" << std::endl;
}

void RunTestMinecraft() {
	std::string Nickname = "STDev";
	bool DevelopingVersion = true;
	bool DebugVersion = true;

	std::string Javaw = "W:\\STLauncher\\S\\j\\bin\\javaw.exe";
	std::string MinecraftPath = "W:\\STLauncher\\S\\m";

	std::string AssetsPath = MinecraftPath + "\\assets";
	std::string MinecraftVersionFolder = (DevelopingVersion ? "W:\\Other\\SurvivalTools\\Version" : MinecraftPath + "\\versions\\1.20.2");
	std::string Natives = MinecraftVersionFolder + "\\natives";
	std::string LibrariesPath = MinecraftPath + "\\libraries";
	std::string GameJAR = MinecraftVersionFolder + "\\1.20.2.jar";

	std::string MinMemory = "-Xms2048M";
	std::string MaxMemory = "-Xmx4096M";
	std::string Width = "--width 925";
	std::string Height = "--height 530";
	std::string XUID = "--xuid ";
	std::string ClientID = "--clientId ";
	std::string UUID_ID = "null";//"e793585150c23b01bc55178a6ad7231d";
	//std::string UUID             = "--uuid " + UUID_ID;
	std::string AccessToken = "--accessToken " + UUID_ID;
	std::string AssetIndex = "--assetIndex 8";
	std::string AssetsDir = "--assetsDir " + AssetsPath;
	std::string GameDir = "--gameDir " + MinecraftPath;
	std::string UserName = "--username " + Nickname;
	std::string MainClass = "-Xss2M net.minecraft.client.main.Main";
	std::string LauncherName = "-Dminecraft.launcher.brand=survivaltools-launcher";
	std::string LauncherVersion = "-Dminecraft.launcher.version=0.0.0";
	std::string NativesArguments = "-Djava.library.path=" + Natives + " -Djna.tmpdir=" + Natives + " -Dorg.lwjgl.system.SharedLibraryExtractPath=" + Natives + " -Dio.netty.native.workdir=" + Natives;
	std::string Dump = "-XX:HeapDumpPath=MojangTricksIntelDriversForPerformance_javaw.exe_minecraft.exe.heapdump";
	std::string Encoding = "-Dfile.encoding=UTF-8";
	std::string XX = "-XX:+UnlockExperimentalVMOptions -XX:+DisableExplicitGC -XX:MaxGCPauseMillis=200 -XX:+AlwaysPreTouch -XX:+ParallelRefProcEnabled -XX:+UseG1GC -XX:G1NewSizePercent=30 -XX:G1MaxNewSizePercent=40 -XX:G1HeapRegionSize=8M -XX:G1ReservePercent=20 -XX:InitiatingHeapOccupancyPercent=15 -XX:G1HeapWastePercent=5 -XX:G1MixedGCCountTarget=4 -XX:G1MixedGCLiveThresholdPercent=90 -XX:G1RSetUpdatingPauseTimePercent=5 -XX:+UseStringDeduplication";

	std::vector<std::string> LibrariesFiles = {
		"com\\github\\oshi\\oshi-core\\6.4.5\\oshi-core-6.4.5",
		"com\\google\\code\\gson\\gson\\2.10.1\\gson-2.10.1",
		"com\\google\\guava\\failureaccess\\1.0.1\\failureaccess-1.0.1",
		"com\\google\\guava\\guava\\32.1.2-jre\\guava-32.1.2-jre",
		"com\\ibm\\icu\\icu4j\\73.2\\icu4j-73.2",
		"com\\mojang\\authlib\\5.0.47\\authlib-5.0.47",
		"com\\mojang\\blocklist\\1.0.10\\blocklist-1.0.10",
		"com\\mojang\\brigadier\\1.1.8\\brigadier-1.1.8",
		"com\\mojang\\datafixerupper\\6.0.8\\datafixerupper-6.0.8",
		"com\\mojang\\logging\\1.1.1\\logging-1.1.1",
		"ru\\tln4\\empty\\0.1\\empty-0.1",
		"com\\mojang\\text2speech\\1.17.9\\text2speech-1.17.9",
		"commons-codec\\commons-codec\\1.16.0\\commons-codec-1.16.0",
		"commons-io\\commons-io\\2.13.0\\commons-io-2.13.0",
		"commons-logging\\commons-logging\\1.2\\commons-logging-1.2",
		"io\\netty\\netty-buffer\\4.1.97.Final\\netty-buffer-4.1.97.Final",
		"io\\netty\\netty-codec\\4.1.97.Final\\netty-codec-4.1.97.Final",
		"io\\netty\\netty-common\\4.1.97.Final\\netty-common-4.1.97.Final",
		"io\\netty\\netty-handler\\4.1.97.Final\\netty-handler-4.1.97.Final",
		"io\\netty\\netty-resolver\\4.1.97.Final\\netty-resolver-4.1.97.Final",
		"io\\netty\\netty-transport-classes-epoll\\4.1.97.Final\\netty-transport-classes-epoll-4.1.97.Final",
		"io\\netty\\netty-transport-native-unix-common\\4.1.97.Final\\netty-transport-native-unix-common-4.1.97.Final",
		"io\\netty\\netty-transport\\4.1.97.Final\\netty-transport-4.1.97.Final",
		"it\\unimi\\dsi\\fastutil\\8.5.12\\fastutil-8.5.12",
		"net\\java\\dev\\jna\\jna-platform\\5.13.0\\jna-platform-5.13.0",
		"net\\java\\dev\\jna\\jna\\5.13.0\\jna-5.13.0",
		"net\\sf\\jopt-simple\\jopt-simple\\5.0.4\\jopt-simple-5.0.4",
		"org\\apache\\commons\\commons-compress\\1.22\\commons-compress-1.22",
		"org\\apache\\commons\\commons-lang3\\3.13.0\\commons-lang3-3.13.0",
		"org\\apache\\httpcomponents\\httpclient\\4.5.13\\httpclient-4.5.13",
		"org\\apache\\httpcomponents\\httpcore\\4.4.16\\httpcore-4.4.16",
		"org\\apache\\logging\\log4j\\log4j-api\\2.19.0\\log4j-api-2.19.0",
		"org\\apache\\logging\\log4j\\log4j-core\\2.19.0\\log4j-core-2.19.0",
		"org\\apache\\logging\\log4j\\log4j-slf4j2-impl\\2.19.0\\log4j-slf4j2-impl-2.19.0",
		"org\\joml\\joml\\1.10.5\\joml-1.10.5",
		"org\\lwjgl\\lwjgl-glfw\\3.3.2\\lwjgl-glfw-3.3.2",
		"org\\lwjgl\\lwjgl-glfw\\3.3.2\\lwjgl-glfw-3.3.2-natives-windows",
		"org\\lwjgl\\lwjgl-glfw\\3.3.2\\lwjgl-glfw-3.3.2-natives-windows-arm64",
		"org\\lwjgl\\lwjgl-glfw\\3.3.2\\lwjgl-glfw-3.3.2-natives-windows-x86",
		"org\\lwjgl\\lwjgl-jemalloc\\3.3.2\\lwjgl-jemalloc-3.3.2",
		"org\\lwjgl\\lwjgl-jemalloc\\3.3.2\\lwjgl-jemalloc-3.3.2-natives-windows",
		"org\\lwjgl\\lwjgl-jemalloc\\3.3.2\\lwjgl-jemalloc-3.3.2-natives-windows-arm64",
		"org\\lwjgl\\lwjgl-jemalloc\\3.3.2\\lwjgl-jemalloc-3.3.2-natives-windows-x86",
		"org\\lwjgl\\lwjgl-openal\\3.3.2\\lwjgl-openal-3.3.2",
		"org\\lwjgl\\lwjgl-openal\\3.3.2\\lwjgl-openal-3.3.2-natives-windows",
		"org\\lwjgl\\lwjgl-openal\\3.3.2\\lwjgl-openal-3.3.2-natives-windows-arm64",
		"org\\lwjgl\\lwjgl-openal\\3.3.2\\lwjgl-openal-3.3.2-natives-windows-x86",
		"org\\lwjgl\\lwjgl-opengl\\3.3.2\\lwjgl-opengl-3.3.2",
		"org\\lwjgl\\lwjgl-opengl\\3.3.2\\lwjgl-opengl-3.3.2-natives-windows",
		"org\\lwjgl\\lwjgl-opengl\\3.3.2\\lwjgl-opengl-3.3.2-natives-windows-arm64",
		"org\\lwjgl\\lwjgl-opengl\\3.3.2\\lwjgl-opengl-3.3.2-natives-windows-x86",
		"org\\lwjgl\\lwjgl-stb\\3.3.2\\lwjgl-stb-3.3.2",
		"org\\lwjgl\\lwjgl-stb\\3.3.2\\lwjgl-stb-3.3.2-natives-windows",
		"org\\lwjgl\\lwjgl-stb\\3.3.2\\lwjgl-stb-3.3.2-natives-windows-arm64",
		"org\\lwjgl\\lwjgl-stb\\3.3.2\\lwjgl-stb-3.3.2-natives-windows-x86",
		"org\\lwjgl\\lwjgl-tinyfd\\3.3.2\\lwjgl-tinyfd-3.3.2",
		"org\\lwjgl\\lwjgl-tinyfd\\3.3.2\\lwjgl-tinyfd-3.3.2-natives-windows",
		"org\\lwjgl\\lwjgl-tinyfd\\3.3.2\\lwjgl-tinyfd-3.3.2-natives-windows-arm64",
		"org\\lwjgl\\lwjgl-tinyfd\\3.3.2\\lwjgl-tinyfd-3.3.2-natives-windows-x86",
		"org\\lwjgl\\lwjgl\\3.3.2\\lwjgl-3.3.2",
		"org\\lwjgl\\lwjgl\\3.3.2\\lwjgl-3.3.2-natives-windows",
		"org\\lwjgl\\lwjgl\\3.3.2\\lwjgl-3.3.2-natives-windows-arm64",
		"org\\lwjgl\\lwjgl\\3.3.2\\lwjgl-3.3.2-natives-windows-x86",
		"org\\slf4j\\slf4j-api\\2.0.7\\slf4j-api-2.0.7"
	};
	std::string Libraries = "-cp ";
	for (size_t i = 0; i < LibrariesFiles.size(); i++) {
		Libraries += LibrariesPath + "\\" + LibrariesFiles[i] + ".jar;";
	}
	Libraries += GameJAR;

	std::vector<std::string> Arguments = {};
	Arguments.push_back(Javaw);
	Arguments.push_back(MinMemory);
	Arguments.push_back(MaxMemory);
	Arguments.push_back(XX);
	Arguments.push_back(Encoding);
	Arguments.push_back(Dump);
	Arguments.push_back(NativesArguments);
	Arguments.push_back(LauncherName);
	Arguments.push_back(LauncherVersion);
	Arguments.push_back(Libraries);
	Arguments.push_back(MainClass);
	Arguments.push_back(UserName);
	Arguments.push_back(GameDir);
	Arguments.push_back(AssetsDir);
	Arguments.push_back(AssetIndex);
	//Arguments.push_back(UUID);
	Arguments.push_back(AccessToken);
	Arguments.push_back(ClientID);
	Arguments.push_back(XUID);
	Arguments.push_back(Width);
	Arguments.push_back(Height);
	if (DebugVersion) { Arguments.push_back("--debug"); }

	/* Добавление аргументов */
	std::ostringstream oss;
	for (size_t i = 0; i < Arguments.size(); i++) {
		oss << Arguments[i];
		if (i != Arguments.size() - 1) {
			oss << " ";
		}
	}

	std::string ResultRunCommand = oss.str();
	std::cout << "Result command:" << std::endl;
	std::cout << ResultRunCommand << std::endl;
	std::atomic<bool> MinecraftRunning(true);
	std::thread MinecraftLogThread(ConnectMinecraftLog, std::ref(MinecraftRunning));
	system(ResultRunCommand.c_str());
	MinecraftRunning = false;

	if (MinecraftLogThread.joinable()) {
		MinecraftLogThread.join();
	}
}

void TestLaunch(int argc, char* argv[]) {
	if (argc <= 1) {
		RunTestMinecraft();
	}
	else {
		char* Argument2 = argv[1];
		std::cout << "Run: " << Argument2 << std::endl;

		if (Argument2 == "Compile" && argc == 6) {
			Tool_Compile(argv[2], argv[3], argv[4], argv[5]);
		}
		else if (Argument2 == "UpdateResources" && argc == 4) {
			Tool_UpdateResources(argv[2], argv[3]);
		}
		else {
			std::cout << "Not found: " << Argument2 << std::endl << "Or not has needed arguments!";
		}
	}
}