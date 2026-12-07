
#include <iostream>
#include <string>
using namespace std;

int main()
{
    string data;
    int choice;

    cout << "=====================================\n";
    cout << "       LINE CODING TECHNIQUES\n";
    cout << "=====================================\n";

    cout << "Enter Binary Data: ";
    cin >> data;

    // Check whether input is binary
    for (int i = 0; i < data.length(); i++)
    {
        if (data[i] != '0' && data[i] != '1')
        {
            cout << "Invalid Input! Enter only 0 and 1.\n";
            return 0;
        }
    }

    do
    {
        cout << "\n========== MENU ==========\n";
        cout << "1. Unipolar NRZ\n";
        cout << "2. Polar NRZ\n";
        cout << "3. NRZ Inverted (NRZ-I)\n";
        cout << "4. Bipolar Encoding (AMI)\n";
        cout << "5. Manchester Encoding\n";
        cout << "6. Differential Manchester Encoding\n";
        cout << "7. Exit\n";

        cout << "\nEnter your choice: ";
        cin >> choice;

        switch (choice)
        {
            case 1:
            {
                cout << "\nUnipolar NRZ Encoding:\n";

                for (char bit : data)
                {
                    if (bit == '1')
                        cout << "+1 ";
                    else
                        cout << "0 ";
                }

                cout << endl;
                break;
            }

            case 2:
            {
                cout << "\nPolar NRZ Encoding:\n";

                for (char bit : data)
                {
                    if (bit == '1')
                        cout << "+1 ";
                    else
                        cout << "-1 ";
                }

                cout << endl;
                break;
            }

            case 3:
            {
                cout << "\nNRZ Inverted (NRZ-I) Encoding:\n";

                int level = -1;

                for (char bit : data)
                {
                    if (bit == '1')
                        level = -level;

                    cout << level << " ";
                }

                cout << endl;
                break;
            }

            case 4:
            {
                cout << "\nBipolar AMI Encoding:\n";

                int level = -1;

                for (char bit : data)
                {
                    if (bit == '1')
                    {
                        level = -level;
                        cout << level << " ";
                    }
                    else
                    {
                        cout << "0 ";
                    }
                }

                cout << endl;
                break;
            }

            case 5:
            {
                cout << "\nManchester Encoding:\n";

                for (char bit : data)
                {
                    if (bit == '1')
                        cout << "-1 +1  ";
                    else
                        cout << "+1 -1  ";
                }

                cout << endl;
                break;
            }

            case 6:
            {
                cout << "\nDifferential Manchester Encoding:\n";

                int previous = -1;

                for (char bit : data)
                {
                    // 0 causes transition at beginning
                    if (bit == '0')
                        previous = -previous;

                    // First half of bit
                    cout << previous << " ";

                    // Mandatory transition at middle
                    previous = -previous;

                    // Second half of bit
                    cout << previous << " ";
                }

                cout << endl;
                break;
            }

            case 7:
            {
                cout << "\nExiting Program...\n";
                break;
            }

            default:
            {
                cout << "\nInvalid Choice! Please enter 1 to 7.\n";
            }
        }

    } while (choice != 7);

    return 0;
}
