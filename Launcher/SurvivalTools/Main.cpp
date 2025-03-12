#include <Windows.h>
#include <iostream>

#include "TestLauncher.h";

int main(int argc, char* argv[]) {
	std::locale::global(std::locale("en_US.UTF-8"));
	std::wcout.imbue(std::locale());
	SetConsoleOutputCP(CP_UTF8);

	std::cout << "This is a test version of the SurvivalTools launcher." << std::endl;
	std::cout << "For more information: https://discord.gg/WYWvGb4ggm" << std::endl;
	TestLaunch(argc,argv);
	return 0;
}