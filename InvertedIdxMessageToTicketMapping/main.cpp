#include<bits/stdc++.h>

using namespace std;

// --- 1. Core Entities ---
class Ticket {
private:
    int ticketId;
    string content;
public:
    Ticket(int ticketId, string content) : ticketId(ticketId), content(content) {}
    int getId() const { return ticketId; }
    string getContent() const { return content; }
};

class Message {
private:
    string content;
    string mid;
public:
    Message(string mid, string content) : mid(mid), content(content) {}
    string getContent() const { return content; }
    string getId() const { return mid; }
};

// --- 2. String Sanitizer Helper ---
class TextProcessor {
public:
    static string sanitize(string word) {
        string cleanWord = "";
        for (char c : word) {
            if (isalnum(c)) {
                cleanWord += tolower(c);
            }
        }
        return cleanWord;
    }
};

// --- 3. Interfaces ---
class MappingInterface {
public:
    virtual vector<int> getMappings(const string& word) = 0;
    virtual ~MappingInterface() {} // Always need virtual destructor in interfaces
};

// --- 4. The Inverted Index ---
class InvertedIdx : public MappingInterface {
private:
    unordered_map<string, unordered_set<int>> wordToTicketIds;
    unordered_set<string> stopWords;

public:
    InvertedIdx(const vector<Ticket>& tickets) {
        // Initialize Stop Words
        stopWords = {"is", "this", "a", "an", "the", "for", "who"};

        // Build the Index
        for (const auto& t : tickets) {
            stringstream ss(t.getContent());
            string word;
            while (ss >> word) {
                string cleanWord = TextProcessor::sanitize(word);
                
                // Skip empty strings and stop words
                if (!cleanWord.empty() && stopWords.find(cleanWord) == stopWords.end()) {
                    wordToTicketIds[cleanWord].insert(t.getId());
                }
            }
        }
    }

    vector<int> getMappings(const string& word) override {
        if (wordToTicketIds.find(word) == wordToTicketIds.end()) {
            return {};
        }
        vector<int> temp(wordToTicketIds[word].begin(), wordToTicketIds[word].end());
        return temp;
    }
};

// --- 5. The Matching Service ---
class TicketMatchingService {
private:
    MappingInterface* mapping; // Must be a pointer!

public:
    // Dependency Injection
    TicketMatchingService(MappingInterface* mappingStrategy) {
        this->mapping = mappingStrategy;
    }

    vector<int> getRelevantTicketIds(const Message& msg) {
        stringstream ss(msg.getContent());
        string word;
        unordered_set<int> uniqueTicketIds;

        while (ss >> word) {
            string cleanWord = TextProcessor::sanitize(word);
            if (cleanWord.empty()) continue;

            // Fetch mapped tickets
            vector<int> matchedIds = mapping->getMappings(cleanWord);
            for (int id : matchedIds) {
                uniqueTicketIds.insert(id);
            }
        }

        return vector<int>(uniqueTicketIds.begin(), uniqueTicketIds.end());
    }
};

// --- 6. Execution ---
int main() {
    // 1. Seed Data
    vector<Ticket> db = {
        Ticket(1, "This is an order"),
        Ticket(2, "Who is this order for?")
    };

    // 2. Initialize Index
    InvertedIdx index(db);

    // 3. Inject Dependency into Service
    TicketMatchingService service(&index);

    // 4. Test Query
    Message m1("m1", "When will I get my order?");
    vector<int> results = service.getRelevantTicketIds(m1);

    cout << "Message m1 matches tickets: ";
    for (int id : results) {
        cout << id << " ";
    }
    cout << endl;

    return 0;
}