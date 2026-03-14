@echo off
echo Compiling...
if not exist out mkdir out

javac -d out ^
  src\com\bank\models\Transaction.java ^
  src\com\bank\models\Account.java ^
  src\com\bank\models\User.java ^
  src\com\bank\exceptions\InsufficientFundsException.java ^
  src\com\bank\exceptions\UserNotFoundException.java ^
  src\com\bank\exceptions\InvalidAmountException.java ^
  src\com\bank\exceptions\DuplicateUserException.java ^
  src\com\bank\storage\DataStore.java ^
  src\com\bank\storage\FileHandler.java ^
  src\com\bank\logger\TransactionLogger.java ^
  src\com\bank\services\AuthService.java ^
  src\com\bank\services\BankService.java ^
  src\com\bank\ui\ConsoleUI.java ^
  src\com\bank\Main.java

if %errorlevel% neq 0 (
    echo.
    echo Compilation FAILED. Check errors above.
    pause
    exit /b 1
)

echo Compilation successful!
echo.
java -cp out com.bank.Main
pause