#include <algorithm>
#include <string>

/* Заменить все символы в строке с одного на другой */
std::string ReplaceAllChars(std::string* S, char* That, char* ToThat) {
	std::string R = *S;
	std::replace(R.begin(), R.end(), That, ToThat);
	return R;
}