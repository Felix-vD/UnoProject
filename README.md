## UNO GAME: PROGRAMMING PAIR 6
(Contains Networked Uno Version and Local Uno Version)\
\
**Project Team:** Umair Aamir Mirza (s2928558) and Felix van Delden (s3087573).\
**Instructional video: https://1drv.ms/u/s!ArdF25Vjh3PngYohFJwrYQtaUjXbyQ?e=fhBMtB**

## DESCRIPTION:
    This project contains two versions of Uno that were both developed on the course of the module.
The local version was created first before we learned extensively about networking and threading.
The reason for the inclusion of the Local Uno Version was so that the JUnit testing for the GameLogic classes was accessible
easily. Over a network connection, it becomes increasingly difficult to make proper JUnit Tests as the game is dependent on Network Connections,
Multi-Threading, Message Distribution, and the input received for the GameLogic classes happens externally from another client.
Therefore, JUnit testing (unit testing in general), was attempted to be conducted on aspects of the game that are modular and can be tested
for their functionality in an independent manner. The GameLogic for the extra feature of Seven-O Uno in the Networked Uno Version follows the same
logical base as the rules dictate; however, due to the fact that the class(es) needed to be adapted for facilitating a network connection,
the testing for most network features was limited. The development for the project followed the mindset of developing several intrinsically related classes
together, whilst making the project more modular in nature. Modularity in our case refers to the fact that common classes are kept together, and MVC structure
helped greatly with this.

    For this project, we chose to implement the additional feature: Seven-O Uno, Team-Play.
Progressive Uno was almost developed to completion, but some persistent bugs mean that it is not robustly tested and is likely to crash. Furthermore, the chat
was developed for debugging purposes, but we did not have enough time to successfully implement it.

For more information about why we made this decision, please refer to the Project Report accompanying this project file.

## INSTALLATION/PROCEDURE FOR LOCAL GAME:
In order to run the local version of the game, you will need to go to the class called UnoGame and run the main method of this class.
This will initialize the game and then the appropriate dialogue boxes will be provided so that you may follow along.

Note: Adding players is done as follows, assuming that you would like to add two players:

What you shall type is - \
Umair (and press enter)\
Felix (and press enter)\
x (to stop adding human players)

Keep in mind that the TUI will display a message after each player has been added, indicating the number of spaces still available.

After this, the game of Uno begins (depending on the game-mode).

You may play till the end of the round, and even till the end of the game itself. Scores will be displayed at every turn, and the game of Uno
works until the winner yields 500 points. Unfortunately, the local version of the game requires your input in order to be played. For this reason, the Networked
Server facilitates an excellent method to quickly test the GameLogic. This will be described below in the section called **COMPUTER-PLAYER SET-UP FOR TESTING**. 

    There are also sufficient JUnit tests provided for each class which can be run to deduce the functional processes of the game.

As stated by the short information piece above, there are sufficient JUnit tests for the Local Version of the game that you may use to your advantage when testing the game.

## INSTALLATION/PROCEDURE FOR NETWORKED GAME:
The more sophisticated setup is for the Networked Game. For initializing the Networked Game, you may follow the steps below, and additionally, a short video link will be provided to further emphasize on the instructions.

    It is imperative to note that by default, the server starts at port number 7010, and the IP address to use is localhost.
    The game can run on another port number as well (if you change the PORT_NUMBER constant in NetowrkServer), but for convenience and consistency, 7010 was selected.
1. Please visit the class called NetworkServer. This is located in the package NetworkServer. You may begin by running this class by activating the main method located at the bottom. For this section, we are focused on testing the Network Connections, so you may type N at the first prompt provided. You may begin by running this class (only a single instance is required).
2. Now, you may visit the class called NetworkClient (of which multiple instances can be run). If for some reason the NetworkClient is unable to run multiple instances, please right-click on an area inside the class and select "Modify Run Configurations" --> "Modify Options" --> Select "Allow Multiple Instances". For this class, you may begin as many instances as you require, keeping in mind that only a maximum of 10 people can play a game of Uno. Please also bear in mind the fact that you may only add computer players that meet the requirement for the number of spaces still available.
3. Upon running an instance of NetworkClient, you are asked for your name (please make sure to use unique names: if a name is not unique, the connection is terminated). After this, you are asked for the IP address and port number (localhost and 7000 respectively).
   1. Note that if you are testing for invalid input at this stage, it may seem like the input for IP Address causes the game to crash, but this is not the case. Please wait momentarily as it takes time to determine whether not an invalid IP address exists.
   2. Please pay attention to the first instance of NetworkClient that you run: this one will become the admin for the game (note that there may be fluctuations in the TUI when players join, but the selection for the number of Computer Players and GameMode remains unchanged).
4. After you have connected the clients that you desire, you will notice that the screen for the admin requests for the number of computer players and later the game mode. Please make the selection as you desire, keeping in mind the available spaces.
   1. Note that requesting a number of computer players that is larger than 8 will result in an invalid command, and you will be asked to re-enter. However, if you enter more players than there are spaces, the game will only add enough computer players to fill up the spaces before commencing.
   2. Note that there is a chance that with sporadic incoming messages, the typing prompt "> " may not be visible: the input for the admin still works regardless of this case.
5. After the admin types the number of computer players, upon choosing the game mode, the game shall start AUTOMATICALLY. The TUI will depict whether it is your turn, your cards, the scores of the players, and the players themselves in order.
   1. Note that computer players are by default named "BOTX", with X representing a number.
6. You may now begin to play the game accordingly, and can easily observe the multiple screens being updated after each turn.
7. At this point, you can play the game until completion and test it as you may want to. Scoreboards are printed as needed when a round ends.
8. Please also note that to a certain extent, players leaving the game has been managed by the Network Connection.


    Please note that terminating the server will terminate all players. Additionally, players may leave so long as the size of the players is >= 2.
    If the above condition is not held, the game will terminate and the server will send a termination message stating that there are not enough
    players to continue the game with.

    The protocol used by the Project is from Team Anton, Valeri, and Maarten. It was adopted and implemented, but some improvements were made to it
    with respect to the needs of the project itself. We were also Discussion Leaders for the Protocol Session, and contributed greatly to the development of the 
    protocol itself.

    As an additional aspect to pay attention to, the Server prints out the incoming and outgoing activity, so it may also be beneficial for any person
    testing the game to make use of the display on the Server to observe how the progression of the game is occurring with regards to the Protocol Messages being sent and received.

You can watch how other clients are notified of the decision you make in their run-windows.

## COMPUTER-PLAYER SET-UP FOR TESTING:
In this section, we will address how you may use the Computer Players to play amongst themselves to test the execution pattern of the game. These Computer Players are located on the server-side, 
meaning that it is essentially a mechanism that GameLogic and other features of the Server can be adequately tested within seconds. What you will need to do is the following:
1. Please stop any running executions of NetworkClient or NetworkServer. 
2. Please visit the NetworkServer class (in the NetworkServer package) and run the main method.
3. At this stage, you are informed about the possibility of starting a Computer Player Server session. You will type "Y" in this dialogue exchange.
4. After this, you are able to see the fact that it requests for the Game Mode and then the number of ComputerPlayers. Please make sure that the number of computer players is between 2 and 10 (inclusive).
5. After this, the run will complete instantaneously, after which you can see how the game execution went in each round and whether the rules of Uno were respected for each game-mode. 
6. You may scroll up and down as you would want to within the execution of the terminal to assess the point distribution and all. 
7. (Note that for Progressive Uno, the execution is likely to crash or not run, as this Game-Mode was not fully developed).

## JUNIT TESTING GUIDE AND EXPLANATION:
This project made use of JUnit testing wherever possible: the Local Game has extensive JUnit testing for the logical elements of the game-modes, creation of cards, and many other instances. 
In hindsight, the Local Game essentially exists on the Server with input from Users simply manipulating the data (which is still intact as each user is mapped to a Player from the local version of the game). 
This being said, it is still imperative to note that there were some key differences moving from the Local Version to the Networked Version, so though it may seem that some tests are redundant, or testing
for the same cases, this does not account for the fact that even though the same game is being played, as in, the logic remains the same, how the logic is applied is completely different which is why
more network features were tested on the Networked Version. Furthermore, there is a connectivity test provided for the Server. There is an important point to note for this test: due to the severity of threading and network inconsistencies, the second test
in the class **NetworkServerTest.java** is a bit sporadic. The first test will perform the handshake and some arbitrary function exchange. The second test is intended to perform an abundance of starting functionalities with an admin and a regular client.
However, this test is very volatile: in most cases, it does not run to completion, in some cases, it receives a different message than expected, and in some cases, it runs perfectly. Due to the nature of network testing,
we printed out all outgoing and incoming requests on the Server to monitor traffic there, and this test, should it work, is simply an addition to a series of well-documented System tests that can be found in the report.
    
    You will find the JUnit tests in the folder named Tests. 

## Final Remarks:
There are JavaDoc descriptions for every method in the project: this is done so that testing is not difficult, and that it is easier to follow the
logic of the code that was used. 