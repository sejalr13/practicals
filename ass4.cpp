
#include <iostream>
#include <string>
using namespace std;

// Function to perform modulo-2 division
string crcDivision(string data, string generator)
{
    string temp = data;

    for (int i = 0; i <= (int)data.length() -
                            (int)generator.length(); i++)
    {
        if (temp[i] == '1')
        {
            for (int j = 0; j < (int)generator.length(); j++)
            {
                temp[i + j] =
                    (temp[i + j] == generator[j]) ? '0' : '1';
            }
        }
    }

    return temp.substr(data.length() -
                       generator.length() + 1);
}

int main()
{
    string data, generator, appended, remainder, codeword;
    string received, check;

    int position;

    cout << "====================================\n";
    cout << "     CRC ERROR DETECTION\n";
    cout << "====================================\n";

    cout << "Enter binary data: ";
    cin >> data;

    cout << "Enter generator polynomial: ";
    cin >> generator;

    // Validate input
    for (char c : data)
    {
        if (c != '0' && c != '1')
        {
            cout << "Invalid binary data!\n";
            return 0;
        }
    }

    for (char c : generator)
    {
        if (c != '0' && c != '1')
        {
            cout << "Invalid generator polynomial!\n";
            return 0;
        }
    }

    if (generator.length() < 2 ||
        generator[0] != '1' ||
        generator.find('1') == string::npos)
    {
        cout << "Invalid generator polynomial!\n";
        return 0;
    }

    // Append zeros to original data
    appended = data + string(generator.length() - 1, '0');

    // Calculate CRC remainder
    remainder = crcDivision(appended, generator);

    // Generate transmitted codeword
    codeword = data + remainder;

    cout << "\n----- SENDER SIDE -----\n";
    cout << "Original Data: " << data << endl;
    cout << "Generator: " << generator << endl;
    cout << "CRC Remainder: " << remainder << endl;
    cout << "Transmitted Codeword: " << codeword << endl;

    // Receiver gets the codeword
    received = codeword;

    cout << "\n----- RECEIVER SIDE -----\n";

    cout << "Enter bit position to introduce error "
         << "(0 for no error): ";
    cin >> position;

    if (position < 0 || position > (int)received.length())
    {
        cout << "Invalid bit position!\n";
        return 0;
    }

    // Simulate transmission error
    if (position != 0)
    {
        int index = position - 1;

        received[index] =
            (received[index] == '0') ? '1' : '0';
    }

    cout << "Received Data: " << received << endl;

    // Check received codeword
    check = crcDivision(received, generator);

    cout << "Receiver Remainder: " << check << endl;

    bool error = false;

    for (char c : check)
    {
        if (c != '0')
        {
            error = true;
            break;
        }
    }

    if (error)
    {
        cout << "\nERROR DETECTED!\n";
        cout << "Receiver requests retransmission.\n";

        // Simulate retransmission
        received = codeword;

        cout << "Retransmitted Data: " << received << endl;

        check = crcDivision(received, generator);

        cout << "New Remainder: " << check << endl;

        cout << "No error detected after retransmission.\n";
        cout << "DATA RECEIVED SUCCESSFULLY!\n";
    }
    else
    {
        cout << "\nNO ERROR DETECTED!\n";
        cout << "DATA RECEIVED SUCCESSFULLY!\n";
    }

    return 0;
}
