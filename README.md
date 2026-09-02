---
title: Library
author: Sodiq Raji (rajis2@umanitoba.ca)
date: Fall 2025
---
# Overview
It involves implementing possible activities that can 
be done in library.

# Enterprise 3-Tier Library Management System

A secure, scalable Java application leveraging a traditional 3-tier architecture (Presentation, Business Logic, and Data Access Layers) to manage corporate data assets.

* **Defensive Tier Isolation:** Enforced strict boundaries between the Presentation layer and the Database layer. User inputs never interact directly with the backend json file without passing through the Business Logic layer.
* **Principle of Least Privilege:** Configured database access controls ensuring the application backend only executes explicitly authorized CRUD operations.

# Running

This project was developed using IntelliJ IDEA and uses Maven, so there are two
ways to run it:

1. Open the class called `Main.java` and click the green play button on the
   `main`method.
2. All tests can be run by running the `main` method in `LibrarySystemProjectTest.java`
   in the test folder.



Please look at my test data for the stack in the file named
`stack-test-data.xlsx`.

## Why Franklin is a bad programmer

* `BadStack1`
   * My test cases said that the stack is empty when trying to pop and peek my data,
     so I believe there is a bug in the pop() and peek().Also, the isEmpty() returns true
     when there is still data left in the stack
   * All other methods seemed to work correctly based on the tests I had.
* `BadStack2`
  * My test cases said that the stack is removing the same item twice when calling the pop() twice instead of removing 
      two different data and my size() is returning a value > 0 after removing all the items from the stack.
  * All other methods seemed to work correctly based on the tests I had.
* `BadStack3`
  * My test cases said that the stack Size() is incorrect after adding 2 data. It returned just 1 instead of 2
  * All other methods seemed to work correctly based on the tests I had.
* `BadStack4`
  * My test cases said that the stack is empty when I called peek() twice, which proofs the peek() is 
      removing the data when it is called instead of just returning the data only without removing it.
  * All other methods seemed to work correctly based on the tests I had.
* `BadStack5`
  * My test cases didn't fail in this case. All methods seemed to work correctly based on the tests I had

# Flows of interaction

## Diagrams

### LIBRARY SYSTEM

```mermaid
flowchart TD
   subgraph LIBRARY SYSTEM
      libraryscreen[[Library Screen]]
      libraryscreen ==New member==> RegisterPage
      libraryscreen ==Existing member==> loginPage
      libraryscreen ==end ==> endProgram

      log{logout}
      endProgram[[End of Program]]
      saveUser{save user}
      loginPage[login Page]
      userExist{User available}
      chooseItems{Use Library}
      returnM{return specificMedia}
      reviewR{read reviews}
      reviewA{Add reviews}
      timeCategory{timeCategory}
      specificTime{specificTime}
      addMedia{addMedia}
      specificCategory{chosen Resource}
      displayPath{displayPath}
      reviewExit{exit}
      yes{joined}


      RegisterPage ==userInformation==>saveUser
      saveUser -.user was registered.->loginPage
      saveUser -.user wasn't registered.->RegisterPage
      saveUser -.user already existed.->loginPage
      loginPage==login information==>userExist
      userExist -. user doesn't exit.->loginPage
      userExist -. user doesn't exit.->libraryscreen
      userExist-.available Libraries.->ChooseLibrary

      chooseItems-.invalid input.->ChooseLibrary
      ChooseLibrary == selected library==>chooseItems
      chooseItems== log out==>log
      log --. backtomenu --> libraryscreen

      chooseItems== media/resources ==>path
      path == resources ==>showCategory
      showCategory == chosen category ==> selectedResource
      selectedResource == chosen Resource ==> specificCategory
      specificCategory -. display Path .-> chooseItems
      path == mediaType ==> mediaType
      mediaType == mediaCategory ==> mediaCategory
      mediaCategory == availableMediaTypeAndCategory ==> availableMediaTypeAndCategory
      availableMediaTypeAndCategory == selected media ==> displayPath
      displayPath -. display path .-> chooseItems

      chooseItems== media actions==>borrowMedia
      borrowMedia ==display MediaType ==> mediaType
      mediaType == display mediaCategory ==> mediaCategory
      mediaCategory == availableMediaTypeAndCategory ==> availableMediaTypeAndCategory
      availableMediaTypeAndCategory == selected media ==> addMedia
      addMedia -. media added .-> chooseItems
      addMedia -. offender .-> returnMedia
      addMedia -.join waitlist .->yes/no
      yes/no == no ==> chooseItems
      yes/no == yes ==> yes
      yes -. joined .-> chooseItems
      addMedia -. out of stock .-> joinWaitlist
      joinWaitlist == decision ==> yes/no

      chooseItems == Media borrowed==>returnMedia
      returnMedia == return ==> returnM
      returnM -.selected Media .-> reviewOption
      reviewOption == read ==>reviewR
      reviewR -. displayReviews .-> chooseItems
      reviewOption == reviewData ==>reviewInformation
      reviewInformation == Add ==>reviewA
      reviewA -. successful .-> chooseItems
      reviewOption == Exit ==>reviewExit
      reviewExit -. use Library .-> chooseItems

      chooseItems == resources actions==>bookResources
      bookResources==selected resource category==>timeCategory
      timeCategory -. selected category .-> timeSlots
      timeSlots == chosen slot ==> specificTime
      specificTime-. successful .->chooseItems

   end        
```

# Domain model

## Changes
1. I removed the day and time class, replaced it with ResourceAppointment class, which uses localDateTime
2. I created a coordinate class
3. I created a LibraryMap class
4. I removed the waitlist from my member class to prevent data redundancy and kept it in the media class
5. I added mediaType, mediaCategory, and coordinate to media class and removed the generic class "SpecificMedia" I used
6. I added resourceType, and coordinate to ResourcesClass and removed the generic class "SpecificResource" I used
7. My review is now added to media and removed from library
8. Included LinkedListStack to my domain model, which implements Stack interface and has an inner Node class

Here is the updated diagram for my domain model:

## Diagram

```mermaid

classDiagram
Review --o Member
Media--*Review
MemberWaitlist--o Member
Media --* MediaCategory
Media --* MediaType
Resources --* ResourcesType
Resources --* ResourceAppointment
ResourceAppointment --o Member
Media--* MemberWaitlist
Library --* Resources
Library --*Media
Library --* LibraryMap
LibrarySystem --* Member
LibrarySystem --* Library
Media --*Coordinate
Resources --*Coordinate
LinkedListStack --o Coordinate
Stack <|-- LinkedListStack
LinkedListStack --* Node


class LibrarySystem{
+HashMap<String, Member> members
+HashMap<String, Library> list of library
+addMember(Member member) true/false
+getMemberByEmail(String email) member
+getLibrary() list of library
+setMembers(HashMap<String, Member> members) void
+getLibraryByName(String libraryName) library
+checkEmail(String email) true/false
}

class LinkedListStack~T~{
   +Node~T~ top
   +int size
   +LinkedListStack() //constructor
   +push(~T~ item) void
   +pop() ~T~
   +size() number
   +isEmpty() true/false
   +peek() ~T~
   +validateStackInvariant() void

}
   class Node~T~{
       <<Innerclass>>
    +Node~T~ next
    +~T~ data
    +Node(Node~T~ node, ~T~ data) // constructor
   }

class Stack ~T~{
    <<interface>>
   +push(~T~ item) void
   +pop()  ~T~
   +isEmpty() true/false
   +peek() ~T~
}

class Member{
+String email
+String firstName
+String lastName
+ArrayList<String> borrowedMedia
+int MAX_BORROWED_MEDIA;
+Members(String email, String firstName, String lastName) //constructor
+getBorrowedMedia() list of borrowedMedia
+getFirstName() text
+getLastName() text
+getEmail() text
+offender() true/false
+addBorrowedMedia(String media) void
+removeBorrowedMedia(String mediaItem) void
+validateMember()

}


class Library{
+String LibraryName
+ArrayList<Media> media
+ArrayList<Resources> resources
+LibraryMap map
+Library(String libraryName) //constructor
+ArrayList<Review> showReview(String name) list of a specific reviewed material
+getMedia() list of media
+ setMedia(ArrayList<Media> media) void
+setResources(ArrayList<Resources> resources) void
+getResources() list of resources
+validateLibrary() void
+getMap()
}

class MediaCategory{
<<Enumeration>>
CHILDREN_BOOKS,
SCIENCE_BOOKS,
HISTORY_BOOKS,
AUDIOBOOK,
EDUCATIONAL,
LANGUAGE,
PODCAST
}

class MediaType{
<<Enumeration>>
BOOK,
CASSETTE_TAPE,
CD
}

class ResourcesType{
<<Enumeration>>
COMPUTER,
STUDY_SPACE
}

class ResourceAppointment{
+Member member
+LocalDateTime startTime
+LocalDateTime endTime
+ResourceAppointment(Member member, LocalDateTime start, LocalDateTime end) // constructor
+getMember() member
+getStartTime() LocalDateTime
+getendTime() LocalDateTime
+validateAppointments() void
}

class MemberWaitlist{
+Member member
+int position
MemberWaitlist(Member member)  // constructor
+checkMemberWaitlist() void
+setPosition(int position) void
+getMember() member
+getPosition() number
+validateMemberWaitlist()
}

class Review{
<<record>>
+String reviewInfo
+String materialReviewed
+Member member
+Review(String reviewInfo, String materialReviewed, String member)  //constructor
+valiateReview()
}

class Resources{
+String name
+ResourcesType resourceType
+Coordinate coordinate
+ArrayList<ResourceAppointment> appointments
+Resources(String name, ResourcesType resourceType) //constructor
+getName() text
+getAppointments() list of resource appointment
+getCoordinate() coordinate
+setCoordinate() void
+getResourceType() ResourceType
+addAppointment(ResourceAppointment appointment) void
+validateResources() void
+isAvailableDate(LocalDateTime endTime, LocalDateTime startTime) true/false


}

class Coordinate{
   <<record>>
 +int x
 +int y
+ Coordinate(int x, int y) 
+boolean equals(Object o) true/false
+validateCoordinate()

}

class LibraryMap{
+char[][] grid 
+LibraryMap(int rows, int cols)
+setCell(int x, int y, char symbol) void
+getGrid() char[][]
+ validateCellAccess(int x, int y) void
+ validateMap() void
}

class Media{
+String name
+MediaType mediaType
+ MediaCategory mediaCategory
+ArrayList<Review> review
+int totalCopies
+Coordinate coordinate
+Queue<MemberWailtlist> waitlists
+Media(String name, int totalMedia, MediaCategory category) //constructor
+getName() text
+waitlistSize() int
+getTotalCopies() int
+getCoordinate() coordinate+setCoordinate() void
+getMediaCategory() MediaCategory
+addReview(Review review) void
+addToWaitlists(MemberWaitlist waitlists) true/false
+reduceMedia() void
+getWaitlists() queue of member waitlist
+getReview() list of reviews
+increaseMedia() void
+getFirstOnWaitlist() MemberWaitlist
+removeWaitlist() void
+validateMedia() void
+setWaitlists(MemberWailtlist waitlists) void
+setWaitlistPosition() void
}



note for Library "Invariant Properties:
    <ul> 
        <li>LibraryName != null</li>
         <li>map.validateMap()</li>
         <li>LibraryName.length() > 4</li>
         <li>loop: all Media in the List of media call the validateMedia() </li>
         <li>loop: all Resources in the List of resources.txt call the validateResources() </li>
    </ul>"

note for Media "Invariant Properties:
    <ul> 
        <li>name != null</li>
         <li>name.length() > 1</li>
         <li>totalMedia >= 0</li>
         <li>mediaType != null</>
        <li>mediaType.toString().length() > 1</>
         <li>mediaCategory != null</>
        <li>mediaCategory.toString().length() > 1</>
        <li>loop: all Review in the List of review call the validateReview() </li>
         <li>loop: all waitlists in the List of waitList call the checkMemberWaitlist() </li>
    </ul>"

note for ResourceAppointment "Invariant Properties:
    <ul> 
        <li>member != null</li>
         <li>startTime != null</li>
         <li>loop: all members in the hashmap List check the key is not null,value != null, key is not blank and call validateMember() on each member stored </li>
          <li>loop: all libraries in the hashmap List check the key is not null,value != null, key is not blank and call validateLibrary() on each library stored </li>
    </ul>"

   note for LibrarySystem "Invariant Properties:
    <ul> 
        <li>members != null</li>
         <li>library != null</li>
         <li>endTime != null</li>
          <li>startTime.isBefore(endTime)</li>
    </ul>"

note for Resources "Invariant Properties:
    <ul> 
        <li>name != null</li>
         <li>name.length() > 1</li>
         <li>resourceType != null</li>
         <li>loop: all ResourceAppointment in the list of appointments call validateAppointments() </li>
    </ul>"

   note for LinkedListStack "Invariant Properties:
    <ul> 
        <li>if (size == 0) {
        top == null}else{
        top != null}</li>
         <li>loop: check if data != null </li>
    </ul>"

   note for Coordinate "Invariant Properties:
    <ul> 
        <li>x >= 0</li>
         <li>y >= 0</li>
    </ul>"

   note for LibraryMap "Invariant Properties:
    <ul> 
        <li>grid != null</li>
         <li>grid[0] > 0</li>
    </ul>"

note for Review "Invariant Properties:
    <ul> 
        <li>reviewInfo != null</li>
         <li>reviewInfo.length() >= 2</li>
        <li>materialReviewed.length() > 1</li>
        <li>materialReviewed != null</li>
         <li>member and call validateMember(</li>
    </ul>"


note for MemberWaitlist "Invariant Properties:
    <ul> 
        <li>member.validateMember()
         <li>Waitlist != 0
    </ul>"

note for Member "Invariant Properties:
    <ul> 
        <li>email != null
        <li>lastName != null
        <li>firstName != null
         <li>email.length() >= 7
        <li>firstName.length() > 1
        <li>lastName.length() > 1
        <li>loop: all Strings in the List of borrowedMedia are not null and med.length()>1</li>
        
    </ul>"
```


