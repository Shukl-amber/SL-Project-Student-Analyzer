#include <bits/stdc++.h>
using namespace std;
typedef long long ll;

string input, temp;
char Class;
int IP[4] = {0}, subnet[4] = {0};
int net_add[4], first[4], broadcast[4];
ll num_hosts;
int choice, cidr;

void Classful_subnet()
{
    subnet[0] = 255;
    Class = 'A';

    if (IP[0] >= 128)
    {
        subnet[1] = 255;
        Class = 'B';
    }
    if (IP[0] >= 192)
    {
        subnet[2] = 255;
        Class = 'C';
    }
    if (IP[0] >= 224)
    {
        subnet[3] = 255;
        Class = 'D';
    }
    if (IP[0] >= 240)
        Class = 'E';
}

void Classless_subnet()
{
    int bits_set = cidr;
    for (int i = 0; i < 4; i++)
    {
        if (bits_set >= 8)
        {
            subnet[i] = 255;
            bits_set -= 8;
        }
        else if (bits_set > 0)
        {
            subnet[i] = 256 - (1 << (8 - bits_set));
            bits_set = 0;
        }
    }

    if (IP[0] < 128)
        Class = 'A';
    else if (IP[0] < 192)
        Class = 'B';
    else if (IP[0] < 224)
        Class = 'C';
    else if (IP[0] < 240)
        Class = 'D';
    else
        Class = 'E';
}

void IP_calc()
{
    for (int i = 0; i < 4; i++)
    {
        net_add[i] = IP[i] & subnet[i];
        first[i] = net_add[i];
        broadcast[i] = net_add[i] | (255 - subnet[i]);
    }

    first[3]++;

    for (int i = 3; i >= 1; i--)
    {
        if (first[i] > 255)
        {
            first[i] = 0;
            first[i - 1]++;
        }
    }

    num_hosts = 1;

    for (int i = 0; i < 4; i++)
        if (subnet[i] != 255)
            num_hosts *= (256 - subnet[i]);

    if (num_hosts > 2)
        num_hosts -= 2;
}

void print_arr(int arr[])
{
    for (int i = 0; i < 4; i++)
    {
        cout << arr[i];
        if (i < 3)
            cout << '.';
    }
}

void parse_IP()
{
    int counter = 0;
    for (int i = 0; i < input.size(); i++)
    {
        switch (input[i])
        {
        case '.':
            IP[counter] = stoi(temp);
            temp = "";
            counter++;
            break;

        case '1':
        case '2':
        case '3':
        case '4':
        case '5':
        case '6':
        case '7':
        case '8':
        case '9':
        case '0':
            temp += input[i];
            break;

        default:
            cout << "Invalid Input" << endl;
            exit(0);
            break;
        }
    }

    if (!temp.empty())
        IP[counter] = stoi(temp);
}

int main()
{
    cout << "Choose addressing type:\n";
    cout << "1. Classful\n";
    cout << "2. Classless\n";
    cout << "Enter choice: ";
    cin >> choice;

    switch (choice)
    {
    case 1:

        cout << "Enter IP Address: ";
        cin >> input;
        parse_IP();
        Classful_subnet();

        break;
    case 2:

        cout << "Enter IP Address: ";
        cin >> input;
        parse_IP();
        cout << "Enter CIDR prefix (e.g., 24 for /24): ";
        cin >> cidr;

        if (cidr < 0 || cidr > 32)
        {
            cout << "Invalid Input.\nMust be between 0 and 32." << endl;
            return 0;
        }

        Classless_subnet();
        break;
    default:
        cout << "Invalid choice!" << endl;
        return 0;
        break;
    }

    IP_calc();

    cout << "\n========== NETWORK INFORMATION ==========\n";

    cout << "IP Address: ";
    print_arr(IP);

    cout << "\nSubnet Mask: ";
    print_arr(subnet);

    if (choice == 2)
        cout << " (/" << cidr << ")";

    if (choice == 1)
    {
        cout << "\nAddressing Type: Classful";
        cout << "\nNetwork Class: " << Class;
    }
    else
    {
        cout << "\nAddressing Type: Classless";
    }
    
    cout << "\n\n============ NETWORK DETAILS ============\n";

    cout << "Network Address: ";
    print_arr(net_add);

    cout << "\nFirst Host Address: ";
    print_arr(first);

    cout << "\nLast Host Address: ";

    int last[4];
    last[0] = broadcast[0];
    last[1] = broadcast[1];
    last[2] = broadcast[2];
    last[3] = broadcast[3] - 1;

    for (int i = 3; i >= 1; i--)
    {
        if (last[i] < 0)
        {
            last[i] = 255;
            last[i - 1]--;
        }
    }

    print_arr(last);

    cout << "\nBroadcast Address: ";
    print_arr(broadcast);

    cout << "\nNumber of Usable Hosts: " << num_hosts << endl;

    return 0;
}
