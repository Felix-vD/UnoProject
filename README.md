## UNO GAME:
(Contains Networked Uno and Local Uno)\
\
**Project Team:** Umair Aamir Mirza (s2928558) and Felix van Delden (s3087573).\

## DESCRIPTION:
    This project contains two versions of Uno that were both developed on the course of the module.
The local version was created first before we learned extensively about networking and threading.
The reason we included the Local version of the game (local meaning that it contains the functionality needed to run on the same device: no networking)
was so that in case there was any need to look at some explicit testing that was done, or any clarification regarding the transition from the 
local game to the networked version, this could be easier to understand. However, the most important version is the Networked Version of the game, placed in
its separate package for ease. 

    For this project, we chose to implement two additional features: Progressive Uno and Seven-O Uno.
For more information about why we made this decision, please refer to the Project Report accompanying this project file.

## INSTALLATION/PROCEDURE FOR LOCAL GAME:
In order to run the local version of the game, you will need to go to the class called UnoGame and run the main method of this class.
This will initialize the game and then the appropriate dialogue boxes will be provided so that you may follow along.

Note: Adding players is done as follows, assuming that you would like to add two players:

What you shall type is - \
Umair (and press enter)\
Felix (and press enter)\
x (to stop adding players)

Keep in mind that the TUI will display a message after each player has been added, indicating the number of spaces still available.

After this, the game of Uno begins (depending on the game-mode).

You may play till the end of the round, and even till the end of the game itself. Scores will be displayed at every turn, and the game of Uno
works until the winner yields 500 points.

    There are also sufficient JUnit tests provided for each class which can be run to deduce the functional processes of the game.

## INSTALLATION/PROCEDURE FOR NETWORKED GAME:
The more sophisticated setup is for the Networked Game. For initializing the Networked Game, you may follow the steps below:

    It is imperative to note that by default, the server starts at port number 7000, and the IP address to use is localhost.
    The game can run on another port number as well, but for convenience and consistency, 7000 was selected.
1. Please visit the class called NetworkServer. You may begin by running this class (only a single instance is required).\
2. Now, you may visit the class called NetworkClient (of which multiple instances can be run). For this class, you may begin as many instances as you require, keeping in mind that only a maximum of 10 people can play a game of Uno.
3. Upon running an instance of NetworkClient, you are asked for your name (please make sure to use unique names: if a name is not unique, the connection is terminated). After this, you are asked for the IP address and port number (localhost and 7000 respectively).
   1. Note that if you are testing for invalid input at this stage, it may seem like the input for IP Address causes the game to crash, but this is not the case. Please wait momentarily as it takes time to determine whether not an invalid IP address exists.
   2. Please pay attention to the first instance of NetworkClient that you run: this one will become the admin for the game.
4. After you have connected the clients that you desire, you will notice that the screen for the admin requests for the number of computer players and later the game mode. Please make the selection as you desire.
   1. Note that requesting a number of computer players that is larger than 8 will result in an invalid command, and you will be asked to re-enter. However, if you enter more players than there are spaces, the game will only add enough computer players to fill up the spaces before commencing.
   2. Note that there is a chance that with sporadic incoming messages, the typing prompt "> " may not be visible: the input for the admin still works regardless of this case.
5. After the admin types the number of computer players, upon choosing the game mode, the game shall start AUTOMATICALLY. The TUI will depict whether it is your turn, your cards, the scores of the players, and the players themselves in order.
   1. Note that computer players are by default named "BOTX", with X representing a number.
6. You may now begin to play the game accordingly, and can easily observe the multiple screens being updated after each turn.
7. At this point, you can play the game until completion and test it as you may want to.


    Please note that terminating the server will terminate all players. Additionally, players may leave so long as the size of the players is >= 2.
    If the above condition is not held, the game will terminate and the server will send a termination message stating that there are not enough
    players to continue the game with.

    The protocol used by the Project is from Team Anton, Valeri, and Maarten. It was adopted and implemented, but some improvements were made to it
    with respect to the needs of the project itself. We were also Discussion Leaders for the Protocol Session, and contributed greatly to the development of the 
    protocol itself.

    As an additional aspect to pay attention to, the Server prints out the incoming and outgoing activity, so it may also be beneficial for any person
    testing the game to make use of the display on the Server to observe how the progression of the game is occurring. 

You can watch how other clients are notified of the decision you make in their run-windows.

## JUnit Testing Guide and Explanation:
This project made use of JUnit testing wherever possible: the Local Game has extensive JUnit testing for the logical elements of the game-modes, creation of cards, and many other instances. 
However, the Networked Version is also sufficiently tested: it includes tests regarding Network connections, and also tests the core logical pieces of the game as it is played over the network.
In hindsight, the Local Game essentially exists on the Server with input from Users simply manipulating the data (which is still intact as each user is mapped to a Player from the local version of the game). 
This being said, it is still imperative to note that there were some key differences moving from the Local Version to the Networked Version, so though it may seem that some tests are redundant, or testing
for the same cases, this does not account for the fact that even though the same game is being played, as in, the logic remains the same, how the logic is applied is completely different which is why
more network features were tested on the Networked Version.
    
    You will find the JUnit tests in the folder named Tests. 

## Final Remarks:
There are JavaDoc descriptions for every method in the project: this is done so that testing is not difficult, and that it is easier to follow the
logic of the code that was used. 